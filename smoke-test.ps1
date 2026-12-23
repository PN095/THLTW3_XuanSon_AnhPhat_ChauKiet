$ErrorActionPreference = "Stop"

function Test-JsonEndpoint {
    param(
        [string]$Name,
        [string]$Url,
        [string]$GatewayRoute
    )

    try {
        $response = Invoke-WebRequest -Uri $Url -Method Get -TimeoutSec 15 -UseBasicParsing
        if ([int]$response.StatusCode -ne 200) {
            throw "Expected HTTP 200, received $($response.StatusCode)"
        }
        if ($response.Headers["X-Gateway-Route"] -ne $GatewayRoute) {
            throw "Expected X-Gateway-Route '$GatewayRoute', received '$($response.Headers['X-Gateway-Route'])'"
        }
        Write-Host "PASS: $Name"
        return ($response.Content | ConvertFrom-Json)
    }
    catch {
        throw "FAIL: $Name - $($_.Exception.Message)"
    }
}

function Test-ExpectedStatus {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Url,
        [int]$ExpectedStatus
    )

    try {
        $response = Invoke-WebRequest -Uri $Url -Method $Method -TimeoutSec 15 -UseBasicParsing
        $actualStatus = [int]$response.StatusCode
    }
    catch {
        if ($null -eq $_.Exception.Response) {
            throw "FAIL: $Name - $($_.Exception.Message)"
        }
        $actualStatus = [int]$_.Exception.Response.StatusCode
    }

    if ($actualStatus -ne $ExpectedStatus) {
        throw "FAIL: $Name - expected HTTP $ExpectedStatus, received HTTP $actualStatus"
    }
    Write-Host "PASS: $Name (HTTP $actualStatus)"
}

Test-JsonEndpoint "Gateway -> Product Service" "http://localhost:8080/api/products" "product-service" | Out-Null
Test-JsonEndpoint "Gateway -> Category Service" "http://localhost:8080/api/categories" "product-service" | Out-Null
Test-JsonEndpoint "Gateway -> User Service" "http://localhost:8080/api/users" "user-service" | Out-Null
Test-JsonEndpoint "Gateway -> Order Service" "http://localhost:8080/api/orders" "order-service" | Out-Null

$body = @{
    userId = 1
    items = @(
        @{ productId = 2; quantity = 1 },
        @{ productId = 4; quantity = 1 }
    )
} | ConvertTo-Json -Depth 4

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/orders" `
        -Method Post -ContentType "application/json" -Body $body -TimeoutSec 30
    if ([int]$response.StatusCode -ne 201) {
        throw "Expected HTTP 201, received $($response.StatusCode)"
    }
    if ($response.Headers["X-Gateway-Route"] -ne "order-service") {
        throw "Expected X-Gateway-Route 'order-service'"
    }
    $order = $response.Content | ConvertFrom-Json
    Write-Host "PASS: Đồng bộ tạo đơn (orderId=$($order.id), total=$($order.total))"
}
catch {
    throw "FAIL: Đồng bộ tạo đơn - $($_.Exception.Message)"
}

Test-ExpectedStatus "Unknown path" "Get" "http://localhost:8080/api/not-a-route" 404
Test-ExpectedStatus "Method predicate rejects DELETE" "Delete" "http://localhost:8080/api/categories" 404

Write-Host "PASS: Tạo lệnh kiểm tra bất đồng bộ bằng:"
Write-Host "docker compose logs --since=30s user-service"

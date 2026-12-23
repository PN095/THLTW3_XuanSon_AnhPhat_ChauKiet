$ErrorActionPreference = "Stop"

function Test-JsonEndpoint {
    param(
        [string]$Name,
        [string]$Url
    )

    try {
        $response = Invoke-RestMethod -Uri $Url -Method Get -TimeoutSec 15
        Write-Host "PASS: $Name"
        return $response
    }
    catch {
        throw "FAIL: $Name - $($_.Exception.Message)"
    }
}

Test-JsonEndpoint "Gateway -> Product Service" "http://localhost:8090/api/products" | Out-Null
Test-JsonEndpoint "Gateway -> Categories" "http://localhost:8090/api/categories" | Out-Null
Test-JsonEndpoint "Gateway -> User Service" "http://localhost:8090/api/users" | Out-Null
Test-JsonEndpoint "Gateway -> Order Service" "http://localhost:8090/api/orders" | Out-Null

$body = @{
    userId = 1
    items = @(
        @{ productId = 2; quantity = 1 },
        @{ productId = 4; quantity = 1 }
    )
} | ConvertTo-Json -Depth 4

try {
    $order = Invoke-RestMethod -Uri "http://localhost:8090/api/orders" `
        -Method Post -ContentType "application/json" -Body $body -TimeoutSec 30
    Write-Host "PASS: Đồng bộ tạo đơn (orderId=$($order.id), total=$($order.total))"
}
catch {
    throw "FAIL: Đồng bộ tạo đơn - $($_.Exception.Message)"
}

Write-Host "PASS: Tạo lệnh kiểm tra bất đồng bộ bằng:"
Write-Host "docker compose logs --since=30s user-service"

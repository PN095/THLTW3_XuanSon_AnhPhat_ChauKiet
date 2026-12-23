package vn.edu.lab5.store.client;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class OrderServiceClient {
    private static final ParameterizedTypeReference<List<Order>> ORDERS = new ParameterizedTypeReference<>() {};

    private final RestTemplate rest;
    private final String baseUrl;

    public OrderServiceClient(RestTemplate rest, @Value("${order.service.url}") String baseUrl) {
        this.rest = rest;
        this.baseUrl = baseUrl;
    }

    public List<Order> findAll() {
        List<Order> orders = rest.exchange(baseUrl + "/api/orders", HttpMethod.GET, null, ORDERS).getBody();
        return orders == null ? List.of() : orders;
    }

    public Order create(CreateOrder request) {
        return rest.postForObject(baseUrl + "/api/orders", request, Order.class);
    }

    public record CreateOrder(Long userId, List<CreateOrderItem> items) {}
    public record CreateOrderItem(Long productId, Integer quantity) {}
    public record Order(Long id, Long userId, String customerName, String customerEmail,
                        String customerPhone, Instant createdAt, BigDecimal total,
                        List<OrderItem> items) {}
    public record OrderItem(Long productId, String productSku, String productName,
                            BigDecimal unitPrice, Integer quantity, BigDecimal lineTotal) {}
}

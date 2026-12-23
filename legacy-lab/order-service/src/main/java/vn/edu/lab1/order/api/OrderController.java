package vn.edu.lab1.order.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vn.edu.lab1.order.client.ProductNotFoundException;
import vn.edu.lab1.order.client.ProductServiceUnavailableException;
import vn.edu.lab1.order.client.UserNotFoundException;
import vn.edu.lab1.order.client.UserServiceUnavailableException;
import vn.edu.lab1.order.domain.OrderEntity;
import vn.edu.lab1.order.service.OrderService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
        return orders.create(request);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return orders.get(id);
    }

    @GetMapping
    public List<OrderResponse> getAll() {
        return orders.getAll();
    }

    public record CreateOrderRequest(
            @NotNull Long userId,
            @NotEmpty List<@Valid CreateOrderItemRequest> items) {
    }

    public record CreateOrderItemRequest(@NotNull Long productId, @NotNull @Min(1) Integer quantity) {
    }

    public record OrderResponse(Long id, Long userId, String customerName, String customerEmail,
                                String customerPhone,
                                Instant createdAt, BigDecimal total,
                                List<OrderItemResponse> items) {
        public static OrderResponse from(OrderEntity order) {
            List<OrderItemResponse> items = order.getItems().stream()
                    .map(item -> new OrderItemResponse(item.getProductId(), item.getProductSku(),
                            item.getProductName(), item.getUnitPrice(), item.getQuantity(), item.getLineTotal()))
                    .toList();
            return new OrderResponse(order.getId(), order.getUserId(), order.getCustomerName(),
                    order.getCustomerEmail(), order.getCustomerPhone(), order.getCreatedAt(),
                    order.getTotal(), items);
        }
    }

    public record OrderItemResponse(Long productId, String productSku, String productName,
                                    BigDecimal unitPrice, Integer quantity, BigDecimal lineTotal) {
    }
}

@RestControllerAdvice
class OrderExceptionHandler {
    @ExceptionHandler(UserNotFoundException.class)
    ResponseEntity<ApiError> userNotFound(UserNotFoundException exception) {
        return ResponseEntity.unprocessableEntity().body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    ResponseEntity<ApiError> productNotFound(ProductNotFoundException exception) {
        return ResponseEntity.unprocessableEntity().body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(ProductServiceUnavailableException.class)
    ResponseEntity<ApiError> productServiceUnavailable(ProductServiceUnavailableException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(UserServiceUnavailableException.class)
    ResponseEntity<ApiError> userServiceUnavailable(UserServiceUnavailableException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ApiError(exception.getMessage()));
    }

    record ApiError(String message) {
    }
}

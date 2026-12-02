package vn.edu.lab1.order.service;

import org.springframework.http.HttpStatus;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.lab1.order.api.OrderController.CreateOrderRequest;
import vn.edu.lab1.order.api.OrderController.OrderResponse;
import vn.edu.lab1.order.client.ProductClient;
import vn.edu.lab1.order.client.UserClient;
import vn.edu.lab1.order.domain.OrderEntity;
import vn.edu.lab1.order.domain.OrderItemEntity;
import vn.edu.shared.events.OrderCreatedMessage;
import vn.edu.lab1.order.repository.OrderRepository;

import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final ProductClient products;
    private final UserClient users;
    private final ApplicationEventPublisher events;

    public OrderService(OrderRepository orders, ProductClient products, UserClient users,
                        ApplicationEventPublisher events) {
        this.orders = orders;
        this.products = products;
        this.users = users;
        this.events = events;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        var user = users.getUser(request.userId());
        OrderEntity order = new OrderEntity(user.id(), user.fullName(), user.email(), user.phone());
        for (var requestedItem : request.items()) {
            var product = products.getProduct(requestedItem.productId());
            order.addItem(new OrderItemEntity(product.id(), product.sku(), product.name(),
                    product.price(), requestedItem.quantity()));
        }
        OrderEntity savedOrder = orders.save(order);
        events.publishEvent(new OrderCreatedMessage(savedOrder.getId(), savedOrder.getUserId(),
                savedOrder.getCustomerName(), savedOrder.getCustomerEmail(),
                savedOrder.getTotal(), savedOrder.getCreatedAt()));
        return OrderResponse.from(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id) {
        return orders.findById(id).map(OrderResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn " + id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAll() {
        return orders.findAll().stream().map(OrderResponse::from).toList();
    }
}

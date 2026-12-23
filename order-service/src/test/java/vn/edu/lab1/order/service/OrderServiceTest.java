package vn.edu.lab1.order.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vn.edu.lab1.order.api.OrderController.CreateOrderItemRequest;
import vn.edu.lab1.order.api.OrderController.CreateOrderRequest;
import vn.edu.lab1.order.client.ProductClient;
import vn.edu.lab1.order.client.ProductNotFoundException;
import vn.edu.lab1.order.client.UserClient;
import vn.edu.lab1.order.client.UserNotFoundException;
import vn.edu.lab1.order.domain.OrderEntity;
import vn.edu.lab1.order.domain.OrderItemEntity;
import vn.edu.lab1.order.repository.OrderRepository;
import vn.edu.shared.events.OrderCreatedMessage;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private OrderRepository orders;

    @Mock
    private ProductClient products;

    @Mock
    private UserClient users;

    @Mock
    private ApplicationEventPublisher events;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createsOrderUsingProductServicePriceSnapshot() {
        when(users.getUser(5L)).thenReturn(new UserClient.UserDetails(
                5L, "Nguyen An", "an@example.com", "0900000001"));
        when(products.getProduct(7L)).thenReturn(new ProductClient.ProductDetails(
                7L, "BMW-TEST", "BMW 320i Test", "Sedan", new BigDecimal("1500000000"),
                3, 1L, "BMW"));
        when(orders.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = orderService.create(new CreateOrderRequest(5L,
                List.of(new CreateOrderItemRequest(7L, 2))));

        assertEquals(new BigDecimal("3000000000"), response.total());
        assertEquals(5L, response.userId());
        assertEquals("an@example.com", response.customerEmail());
        assertEquals("0900000001", response.customerPhone());
        assertEquals("BMW 320i Test", response.items().get(0).productName());
        assertEquals(new BigDecimal("1500000000"), response.items().get(0).unitPrice());
        var callOrder = inOrder(users, products, orders, events);
        callOrder.verify(users).getUser(5L);
        callOrder.verify(products).getProduct(7L);
        callOrder.verify(orders).save(any());
        callOrder.verify(events).publishEvent(any(OrderCreatedMessage.class));
    }

    @Test
    void doesNotPersistOrderWhenProductDoesNotExist() {
        when(users.getUser(5L)).thenReturn(new UserClient.UserDetails(
                5L, "Nguyen An", "an@example.com", "0900000001"));
        when(products.getProduct(999L)).thenThrow(new ProductNotFoundException(999L));

        assertThrows(ProductNotFoundException.class, () -> orderService.create(
                new CreateOrderRequest(5L, List.of(new CreateOrderItemRequest(999L, 1)))));

        verify(orders, never()).save(any());
        verify(events, never()).publishEvent(any(OrderCreatedMessage.class));
    }

    @Test
    void doesNotCallProductsOrPersistWhenUserDoesNotExist() {
        when(users.getUser(999L)).thenThrow(new UserNotFoundException(999L));

        assertThrows(UserNotFoundException.class, () -> orderService.create(
                new CreateOrderRequest(999L, List.of(new CreateOrderItemRequest(7L, 1)))));

        verify(products, never()).getProduct(any());
        verify(orders, never()).save(any());
        verify(events, never()).publishEvent(any(OrderCreatedMessage.class));
    }

    @Test
    void retrievesOrderHistoryFromStoredSnapshotsWithoutCallingOtherServices() {
        var storedOrder = new OrderEntity(5L, "Nguyen An", "an@example.com", "0900000001");
        storedOrder.addItem(new OrderItemEntity(
                7L, "BMW-TEST", "BMW 320i Test", new BigDecimal("1500000000"), 2));
        when(orders.findById(42L)).thenReturn(Optional.of(storedOrder));

        var response = orderService.get(42L);

        assertEquals("Nguyen An", response.customerName());
        assertEquals("BMW 320i Test", response.items().get(0).productName());
        assertEquals(new BigDecimal("1500000000"), response.items().get(0).unitPrice());
        assertEquals(new BigDecimal("3000000000"), response.total());
        verifyNoInteractions(products, users);
    }
}

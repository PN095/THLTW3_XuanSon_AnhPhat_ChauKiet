package vn.edu.lab1.order.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import vn.edu.shared.events.OrderCreatedMessage;

@Component
public class OrderCreatedEventPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final String exchangeName;
    private final String routingKey;

    public OrderCreatedEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${app.messaging.order-exchange}") String exchangeName,
            @Value("${app.messaging.order-created-routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchangeName = exchangeName;
        this.routingKey = routingKey;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishAfterOrderCommit(OrderCreatedMessage message) {
        rabbitTemplate.convertAndSend(exchangeName, routingKey, message);
    }
}

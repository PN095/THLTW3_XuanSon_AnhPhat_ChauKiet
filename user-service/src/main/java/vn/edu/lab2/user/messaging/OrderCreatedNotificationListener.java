package vn.edu.lab2.user.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import vn.edu.shared.events.OrderCreatedMessage;

@Component
public class OrderCreatedNotificationListener {
    private static final Logger log = LoggerFactory.getLogger(OrderCreatedNotificationListener.class);

    @RabbitListener(queues = "${app.messaging.order-created-queue}")
    public void notifyCustomer(OrderCreatedMessage message) {
        log.info("Thông báo đơn hàng {} cho khách hàng {} ({}), tổng tiền: {}",
                message.orderId(), message.customerName(), message.customerEmail(), message.total());
    }
}

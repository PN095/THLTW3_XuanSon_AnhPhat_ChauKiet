package vn.edu.lab1.order.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderMessagingConfiguration {
    @Bean
    Queue orderCreatedQueue(@Value("${app.messaging.order-created-queue}") String queueName) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    TopicExchange orderEventsExchange(@Value("${app.messaging.order-exchange}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    Binding orderCreatedBinding(Queue orderCreatedQueue, TopicExchange orderEventsExchange,
                                @Value("${app.messaging.order-created-routing-key}") String routingKey) {
        return BindingBuilder.bind(orderCreatedQueue).to(orderEventsExchange).with(routingKey);
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}

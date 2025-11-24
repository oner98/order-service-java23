package com.example.order_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // Direct exchange for commands
    public static final String DIRECT_EXCHANGE = "orders.direct";
    public static final String RESERVE_QUEUE = "inventory.reserve.queue";
    public static final String ROUTING_KEY_RESERVE = "order.reserve";

    // Fanout exchange for events
    public static final String FANOUT_EXCHANGE = "orders.fanout";
    public static final String ANALYTICS_QUEUE = "analytics.queue";
    public static final String NOTIFICATION_QUEUE = "notification.queue";

    // Direct Exchange & Queue
    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange(DIRECT_EXCHANGE);
    }

    @Bean
    public Queue reserveQueue() {
        return new Queue(RESERVE_QUEUE, true);
    }

    @Bean
    public Binding reserveBinding(Queue reserveQueue, DirectExchange directExchange) {
        return BindingBuilder.bind(reserveQueue).to(directExchange).with(ROUTING_KEY_RESERVE);
    }

    // Fanout Exchange & Queues
    @Bean
    public FanoutExchange fanoutExchange() {
        return new FanoutExchange(FANOUT_EXCHANGE);
    }

    @Bean
    public Queue analyticsQueue() {
        return new Queue(ANALYTICS_QUEUE, true);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(NOTIFICATION_QUEUE, true);
    }

    @Bean
    public Binding bindAnalytics(Queue analyticsQueue, FanoutExchange fanoutExchange) {
        return BindingBuilder.bind(analyticsQueue).to(fanoutExchange);
    }

    @Bean
    public Binding bindNotification(Queue notificationQueue, FanoutExchange fanoutExchange) {
        return BindingBuilder.bind(notificationQueue).to(fanoutExchange);
    }

    // JSON converter for RabbitMQ messages
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jackson2JsonMessageConverter());
        return template;
    }
}

package com.example.order_service.controller;

import com.example.order_service.dto.CreateOrderRequest;
import com.example.order_service.dto.OrderItem;
import com.example.order_service.command.ReserveStockCommand;
import com.example.order_service.event.OrderPlacedEvent;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final RabbitTemplate rabbitTemplate;

    public OrderController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping
    public ResponseEntity<String> createOrder(@RequestBody CreateOrderRequest req) {

        String orderId = "order-" + System.currentTimeMillis();

        // DIRECT EXCHANGE — ReserveStockCommand
        ReserveStockCommand cmd =
                new ReserveStockCommand("corr-" + System.currentTimeMillis(), orderId, req.getItems());

        MessageProperties cmdProps = new MessageProperties();
        cmdProps.setHeader("messageType", "command");
        cmdProps.setHeader("correlationId", cmd.getCorrelationId());

        Message cmdMsg = rabbitTemplate.getMessageConverter().toMessage(cmd, cmdProps);
        rabbitTemplate.send("orders.direct", "order.reserve", cmdMsg);

        // FANOUT EXCHANGE — OrderPlacedEvent
        OrderPlacedEvent evt =
                new OrderPlacedEvent(orderId, req.getCustomerId(), req.getItems());

        MessageProperties evtProps = new MessageProperties();
        evtProps.setHeader("messageType", "event");
        evtProps.setHeader("correlationId", evt.getOrderId());

        Message evtMsg = rabbitTemplate.getMessageConverter().toMessage(evt, evtProps);
        rabbitTemplate.send("orders.fanout", "", evtMsg);

        return ResponseEntity.accepted().body(orderId);
    }
}

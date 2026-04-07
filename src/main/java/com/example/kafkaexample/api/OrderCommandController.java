package com.example.kafkaexample.api;

import com.example.kafkaexample.messaging.OrderCreatedEvent;
import com.example.kafkaexample.messaging.OrderEventProducer;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Profile("producer")
@RestController
@RequestMapping("/api/orders")
public class OrderCommandController {

    private final OrderEventProducer producer;

    public OrderCommandController(OrderEventProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        String orderId = UUID.randomUUID().toString();
        OrderCreatedEvent event = new OrderCreatedEvent(
                orderId,
                request.customerId(),
                request.amount(),
                request.currency(),
                Instant.now().toString()
        );

        producer.publishOrderCreated(event);

        return ResponseEntity.accepted().body(Map.of(
                "status", "accepted",
                "orderId", orderId
        ));
    }
}

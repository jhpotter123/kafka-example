package com.example.kafkaexample.api;

import com.example.kafkaexample.order.MongoOrderDocument;
import com.example.kafkaexample.order.MongoOrderRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("consumer & mongo")
@RestController
@RequestMapping("/api/orders")
public class MongoOrderQueryController {

    private final MongoOrderRepository orderRepository;

    public MongoOrderQueryController(MongoOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderView> getOrder(@PathVariable String orderId) {
        return orderRepository.findById(orderId)
                .map(this::toView)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private OrderView toView(MongoOrderDocument order) {
        return new OrderView(
                order.orderId(),
                order.customerId(),
                order.amount(),
                order.currency(),
                order.createdAt()
        );
    }
}

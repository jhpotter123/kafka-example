package com.example.kafkaexample.api;

import com.example.kafkaexample.order.OrderEntity;
import com.example.kafkaexample.order.OrderRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("consumer & postgres")
@RestController
@RequestMapping("/api/orders")
public class PostgresOrderQueryController {

    private final OrderRepository orderRepository;

    public PostgresOrderQueryController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderView> getOrder(@PathVariable String orderId) {
        return orderRepository.findById(orderId)
                .map(this::toView)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private OrderView toView(OrderEntity order) {
        return new OrderView(
                order.getOrderId(),
                order.getCustomerId(),
                order.getAmount(),
                order.getCurrency(),
                order.getCreatedAt()
        );
    }
}

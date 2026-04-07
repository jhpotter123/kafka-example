package com.example.kafkaexample.order;

import com.example.kafkaexample.messaging.OrderCreatedEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Profile("postgres")
public class PostgresOrderStore implements OrderStore {

    private final OrderRepository orderRepository;

    public PostgresOrderStore(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public void save(OrderCreatedEvent event) {
        orderRepository.save(new OrderEntity(
                event.orderId(),
                event.customerId(),
                event.amount(),
                event.currency(),
                Instant.parse(event.createdAt())
        ));
    }

    @Override
    public String storageName() {
        return "PostgreSQL";
    }
}

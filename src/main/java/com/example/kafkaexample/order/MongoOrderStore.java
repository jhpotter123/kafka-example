package com.example.kafkaexample.order;

import com.example.kafkaexample.messaging.OrderCreatedEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@Profile("mongo")
public class MongoOrderStore implements OrderStore {

    private final MongoOrderRepository orderRepository;

    public MongoOrderStore(MongoOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public void save(OrderCreatedEvent event) {
        orderRepository.save(new MongoOrderDocument(
                event.orderId(),
                event.customerId(),
                event.amount(),
                event.currency(),
                Instant.parse(event.createdAt())
        ));
    }

    @Override
    public String storageName() {
        return "MongoDB";
    }
}

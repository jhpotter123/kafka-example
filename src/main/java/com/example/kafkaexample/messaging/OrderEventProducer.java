package com.example.kafkaexample.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
    private final String topicOrderCreated;

    public OrderEventProducer(
            KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate,
            @Value("${app.kafka.topic-order-created}") String topicOrderCreated
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicOrderCreated = topicOrderCreated;
    }

    public void publishOrderCreated(OrderCreatedEvent event) {
        kafkaTemplate.send(topicOrderCreated, event.orderId(), event);
        log.info("Published order-created event for orderId={}", event.orderId());
    }
}

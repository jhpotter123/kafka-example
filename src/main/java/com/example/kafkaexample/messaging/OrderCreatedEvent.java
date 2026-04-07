package com.example.kafkaexample.messaging;

public record OrderCreatedEvent(
        String orderId,
        String customerId,
        Double amount,
        String currency,
        String createdAt
) {
}

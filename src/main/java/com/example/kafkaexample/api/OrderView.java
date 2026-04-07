package com.example.kafkaexample.api;

import java.time.Instant;

public record OrderView(
        String orderId,
        String customerId,
        Double amount,
        String currency,
        Instant createdAt
) {
}

package com.example.kafkaexample.order;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "orders")
public record MongoOrderDocument(
        @Id String orderId,
        String customerId,
        Double amount,
        String currency,
        Instant createdAt
) {
}

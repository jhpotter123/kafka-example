package com.example.kafkaexample.messaging;

import com.example.kafkaexample.order.OrderStore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Profile("consumer")
@Service
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

        private final OrderStore orderStore;
    private final S3Client s3Client;
    private final ObjectMapper objectMapper;
    private final String s3Bucket;

    public OrderEventConsumer(
            OrderStore orderStore,
            S3Client s3Client,
            ObjectMapper objectMapper,
            @Value("${app.s3.bucket}") String s3Bucket
    ) {
        this.orderStore = orderStore;
        this.s3Client = s3Client;
        this.objectMapper = objectMapper;
        this.s3Bucket = s3Bucket;
    }

    @KafkaListener(topics = "${app.kafka.topic-order-created}")
    public void consume(OrderCreatedEvent event) {
        log.info("Consuming order-created event for orderId={}", event.orderId());

        String payload = toJson(event);
        orderStore.save(event);

        String s3Key = "orders/" + event.orderId() + ".json";
        s3Client.putObject(
                PutObjectRequest.builder().bucket(s3Bucket).key(s3Key).contentType("application/json").build(),
                RequestBody.fromString(payload)
        );

        log.info("Processed orderId={} and persisted to {} and S3", event.orderId(), orderStore.storageName());
    }

    private String toJson(OrderCreatedEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize OrderCreatedEvent", e);
        }
    }
}

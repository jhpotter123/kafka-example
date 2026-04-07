package com.example.kafkaexample.order;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface MongoOrderRepository extends MongoRepository<MongoOrderDocument, String> {
}

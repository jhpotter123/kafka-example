package com.example.kafkaexample.order;

import com.example.kafkaexample.messaging.OrderCreatedEvent;

public interface OrderStore {

    void save(OrderCreatedEvent event);

    String storageName();
}

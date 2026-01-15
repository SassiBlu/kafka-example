package com.example.kafka.demo.kafka.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class OrderDltConsumer {

    @KafkaListener(topics = "orders-dlt")
    public void onDltMessage(@Payload String message) {
        System.err.println("DLT message received: " + message);
    }
}
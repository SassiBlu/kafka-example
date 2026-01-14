package com.example.kafka.demo.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    // KafkaListener listens to the "orders" topic
    // Spring Kafka automatically creates a consumer and dispatches messages here
    @KafkaListener(topics = "orders")
    public void onOrderCreated(@Payload String orderId, Acknowledgment ack) {
        try {
            // Print the received order ID to the console
            System.out.println("Received order event: " + orderId);

            // Manual acknowledgment: tells Kafka that this message was successfully processed
            // Required because enable-auto-commit is false
            ack.acknowledge();
        } catch (Exception e) {
            // If processing fails, log the error
            // The message is not acknowledged, so Kafka can retry
            System.err.println("Error processing order " + orderId + ": " + e.getMessage());

            // Optional: in production, you could send the message to a Dead Letter Topic (DLT) here
        }
    }
}

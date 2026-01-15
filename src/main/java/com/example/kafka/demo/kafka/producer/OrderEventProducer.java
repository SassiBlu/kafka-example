package com.example.kafka.demo.kafka.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventProducer {

    // KafkaTemplate handles sending messages to Kafka
    // Key and Value types are both String
    private final KafkaTemplate<String, String> kafkaTemplate;

    // Constructor injection for the KafkaTemplate
    // Spring will automatically provide the KafkaTemplate bean
    public OrderEventProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    // Sends an "order created" event to the Kafka topic "orders"
    public void sendOrderCreatedEvent(Long orderId) {
        // Key = orderId.toString() ensures messages for the same order go to the same partition
        // Value = orderId.toString() is the payload sent to consumers
//        kafkaTemplate.send("orders", orderId.toString(), orderId.toString());

        // Send a message with null key so that it goes to a random partition
        kafkaTemplate.send("orders", null, orderId.toString());
        kafkaTemplate.flush();
    }
}

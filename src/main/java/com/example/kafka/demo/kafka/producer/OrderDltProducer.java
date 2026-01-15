package com.example.kafka.demo.kafka.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderDltProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public OrderDltProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendToDlt(String orderId, String reason) {
        kafkaTemplate.send(
                "orders-dlt",
                orderId,
                "Order " + orderId + " failed: " + reason
        );
    }
}

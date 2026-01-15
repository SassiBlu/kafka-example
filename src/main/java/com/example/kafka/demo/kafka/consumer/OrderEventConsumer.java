package com.example.kafka.demo.kafka.consumer;

import com.example.kafka.demo.kafka.producer.OrderDltProducer;
import com.example.kafka.demo.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private final OrderService orderService;
    private final OrderDltProducer dltProducer;

    public OrderEventConsumer(OrderService orderService,
                              OrderDltProducer dltProducer) {
        this.orderService = orderService;
        this.dltProducer = dltProducer;
    }

    @KafkaListener(topics = "orders")
    public void onOrderCreated(@Payload String orderId, Acknowledgment ack) {
        try {
            Long id = Long.parseLong(orderId);

            orderService.markOrderAsProcessing(id);
            Thread.sleep(3000);

            if (Math.random() < 0.3) {
                throw new RuntimeException("Simulated failure");
            }

            orderService.markOrderAsProcessed(id);
            ack.acknowledge();

        } catch (Exception e) {
            System.err.println("Error processing order " + orderId);

            orderService.markOrderAsFailed(Long.parseLong(orderId));

            // Send to Dead Letter Topic
            dltProducer.sendToDlt(orderId, e.getMessage());

            // Acknowledge anyway: we handled the failure
            ack.acknowledge();
        }
    }
}

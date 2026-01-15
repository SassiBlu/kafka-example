package com.example.kafka.demo.service;

import com.example.kafka.demo.kafka.producer.OrderEventProducer;
import com.example.kafka.demo.model.Order;
import com.example.kafka.demo.model.OrderStatus;
import com.example.kafka.demo.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class OrderService {

    // Repository for CRUD operations on Order entities
    private final OrderRepository repository;

    // Kafka producer for sending order-created events
    private final OrderEventProducer producer;

    // Constructor injection: dependencies are explicit and final, improves testability
    public OrderService(OrderRepository repository,
                        OrderEventProducer producer) {
        this.repository = repository;
        this.producer = producer;
    }

    @Transactional // Ensures that the DB save operation is atomic
    public Order createOrder() {
        // Create a new Order instance
        Order order = new Order();
        order.setStatus(OrderStatus.CREATED);   // Set initial status to CREATED
        order.setCreatedAt(Instant.now());      // Record the creation timestamp

        // Save the order to the database
        Order saved = repository.save(order);

        // Send an "order created" event to Kafka after saving
        producer.sendOrderCreatedEvent(saved.getId());

        // Return the saved order
        return saved;
    }

    @Transactional
    public void markOrderAsProcessed(Long orderId) {
        // Retrieve the order by ID, throw if not found
        Order order = repository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        order.setStatus(OrderStatus.PROCESSED);
    }

    @Transactional
    public void markOrderAsProcessing(Long orderId) {
        Order order = repository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.setStatus(OrderStatus.PROCESSING);
    }

    @Transactional
    public void markOrderAsFailed(Long orderId) {
        Order order = repository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.setStatus(OrderStatus.FAILED);
    }

}

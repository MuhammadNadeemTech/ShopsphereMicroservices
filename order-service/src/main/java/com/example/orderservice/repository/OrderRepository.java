package com.example.orderservice.repository;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.example.orderservice.model.Order;

/**
 * REPOSITORY (data layer): saves and reads orders.
 * Orders are kept in memory (they are lost when the app stops).
 */
@Repository
public class OrderRepository {

    private final List<Order> orders = new CopyOnWriteArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public Long nextId() {
        return idCounter.getAndIncrement();
    }

    public Order save(Order order) {
        orders.add(order);
        return order;
    }

    public List<Order> findAll() {
        return orders;
    }
}

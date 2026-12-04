package com.example.orderservice.model;

/** MODEL: the data of one order. */
public record Order(Long id, String productName, int quantity, double totalPrice) {
}

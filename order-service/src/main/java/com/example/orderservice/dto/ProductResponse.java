package com.example.orderservice.dto;

/** DTO: the product data we receive from product-service. */
public record ProductResponse(Long id, String name, double price) {
}

package com.example.orderservice.dto;

/** DTO: the data the client sends to create an order. */
public record OrderRequest(Long productId, int quantity) {
}

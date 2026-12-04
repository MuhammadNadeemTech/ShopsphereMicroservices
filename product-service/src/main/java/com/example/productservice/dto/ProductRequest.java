package com.example.productservice.dto;

/** DTO: the data the client sends to add a new product. */
public record ProductRequest(String name, double price) {
}

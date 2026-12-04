package com.example.productservice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.productservice.dto.ProductRequest;
import com.example.productservice.exception.InvalidProductException;
import com.example.productservice.exception.ProductNotFoundException;
import com.example.productservice.model.Product;
import com.example.productservice.repository.ProductRepository;

/** SERVICE (business layer): the rules and logic live here. */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product addProduct(ProductRequest request) {
        // Business rules: name is required and price must be more than 0
        if (request.name() == null || request.name().isBlank()) {
            throw new InvalidProductException("Product name is required");
        }
        if (request.price() <= 0) {
            throw new InvalidProductException("Product price must be greater than 0");
        }
        return productRepository.save(request.name().trim(), request.price());
    }
}

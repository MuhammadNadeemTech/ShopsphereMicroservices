package com.example.productservice.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.example.productservice.model.Product;

/**
 * REPOSITORY (data layer): the only class that touches the data.
 * Here the "database" is just a list in memory, to keep the project simple.
 * Products added at runtime are lost when the app stops.
 * Later you can replace it with a real database (Spring Data JPA) without changing other layers.
 */
@Repository
public class ProductRepository {

    private final List<Product> products = new CopyOnWriteArrayList<>(List.of(
            new Product(1L, "Laptop", 1200.00),
            new Product(2L, "Phone", 800.00),
            new Product(3L, "Headphones", 150.00)));

    // New products start from id 4, because 1-3 are already used.
    private final AtomicLong idCounter = new AtomicLong(4);

    public List<Product> findAll() {
        return new ArrayList<>(products);
    }

    public Optional<Product> findById(Long id) {
        return products.stream()
                .filter(p -> p.id().equals(id))
                .findFirst();
    }

    public Product save(String name, double price) {
        Product product = new Product(idCounter.getAndIncrement(), name, price);
        products.add(product);
        return product;
    }
}

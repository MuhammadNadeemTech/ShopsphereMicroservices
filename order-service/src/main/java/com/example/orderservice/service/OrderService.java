package com.example.orderservice.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.ProductResponse;
import com.example.orderservice.exception.ProductNotFoundException;
import com.example.orderservice.model.Order;
import com.example.orderservice.repository.OrderRepository;

/**
 * SERVICE (business layer).
 * Here is the microservice part: to create an order we CALL product-service.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    public OrderService(OrderRepository orderRepository, RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
    }

    public Order createOrder(OrderRequest request) {
        ProductResponse product = fetchProduct(request.productId());

        double total = product.price() * request.quantity();
        Order order = new Order(orderRepository.nextId(), product.name(), request.quantity(), total);
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    private ProductResponse fetchProduct(Long productId) {
        try {
            // "product-service" is a service NAME, not a host.
            // Eureka + the load balancer turn it into a real address.
            return restTemplate.getForObject(
                    "http://product-service/products/" + productId,
                    ProductResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ProductNotFoundException(productId);
        }
    }
}

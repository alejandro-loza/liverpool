package com.liverpool.orders.order.domain.port;

import com.liverpool.orders.order.domain.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(String id);
    Page<Order> searchByProductName(String productName, Pageable pageable);
}

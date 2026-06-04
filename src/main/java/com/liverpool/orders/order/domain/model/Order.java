package com.liverpool.orders.order.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record Order(
        String id,
        String userId,
        String userName,
        String userEmail,
        List<OrderItem> items,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        OrderStatus status
) {}

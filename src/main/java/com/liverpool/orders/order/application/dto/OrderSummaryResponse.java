package com.liverpool.orders.order.application.dto;

import com.liverpool.orders.order.domain.model.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderSummaryResponse(
        String id,
        LocalDateTime createdAt,
        String userName,
        BigDecimal totalAmount
) {
    public static OrderSummaryResponse from(Order order) {
        return new OrderSummaryResponse(
                order.id(),
                order.createdAt(),
                order.userName(),
                order.totalAmount()
        );
    }
}

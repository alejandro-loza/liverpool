package com.liverpool.orders.order.application.dto;

import com.liverpool.orders.order.domain.model.Order;
import com.liverpool.orders.order.domain.model.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderSearchResult(
        String id,
        LocalDateTime createdAt,
        String userName,
        String userEmail,
        List<OrderItemDto> items,
        BigDecimal totalAmount,
        String status
) {
    public record OrderItemDto(String productCode, String productName, int quantity, BigDecimal price) {
        public static OrderItemDto from(OrderItem item) {
            return new OrderItemDto(item.productCode(), item.productName(), item.quantity(), item.price());
        }
    }

    public static OrderSearchResult from(Order order) {
        return new OrderSearchResult(
                order.id(),
                order.createdAt(),
                order.userName(),
                order.userEmail(),
                order.items().stream().map(OrderItemDto::from).toList(),
                order.totalAmount(),
                order.status().name()
        );
    }
}

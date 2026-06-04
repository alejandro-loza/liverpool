package com.liverpool.orders.order.infrastructure.persistence;

import com.liverpool.orders.order.domain.model.Order;
import com.liverpool.orders.order.domain.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "orders")
public class OrderDocument {

    @Id
    private String id;
    private String userId;
    private String userName;
    private String userEmail;
    private List<OrderItemDocument> items;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private String status;

    public Order toDomain() {
        return new Order(
                id, userId, userName, userEmail,
                items.stream().map(OrderItemDocument::toDomain).toList(),
                totalAmount, createdAt,
                OrderStatus.valueOf(status)
        );
    }

    public static OrderDocument fromDomain(Order order) {
        return new OrderDocument(
                order.id(),
                order.userId(),
                order.userName(),
                order.userEmail(),
                order.items().stream().map(OrderItemDocument::fromDomain).toList(),
                order.totalAmount(),
                order.createdAt(),
                order.status().name()
        );
    }
}

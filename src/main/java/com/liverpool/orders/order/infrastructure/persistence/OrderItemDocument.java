package com.liverpool.orders.order.infrastructure.persistence;

import com.liverpool.orders.order.domain.model.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDocument {

    private String productCode;
    private String productName;
    private int quantity;
    private BigDecimal price;

    public OrderItem toDomain() {
        return new OrderItem(productCode, productName, quantity, price);
    }

    public static OrderItemDocument fromDomain(OrderItem item) {
        return new OrderItemDocument(item.productCode(), item.productName(), item.quantity(), item.price());
    }
}

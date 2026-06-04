package com.liverpool.orders.order.domain.model;

import java.math.BigDecimal;

public record OrderItem(
        String productCode,
        String productName,
        int quantity,
        BigDecimal price
) {}

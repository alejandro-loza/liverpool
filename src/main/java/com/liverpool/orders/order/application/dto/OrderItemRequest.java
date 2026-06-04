package com.liverpool.orders.order.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OrderItemRequest(
        @NotBlank String productCode,
        @NotBlank String productName,
        @Positive int quantity,
        @Positive BigDecimal price
) {}

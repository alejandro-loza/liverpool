package com.liverpool.orders.user.domain.model;

public record Address(
        String street,
        String postalCode,
        String colony,
        String municipality,
        String state
) {}

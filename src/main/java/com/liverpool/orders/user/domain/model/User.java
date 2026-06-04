package com.liverpool.orders.user.domain.model;

public record User(
        String id,
        String fullName,
        String email,
        Address address
) {}

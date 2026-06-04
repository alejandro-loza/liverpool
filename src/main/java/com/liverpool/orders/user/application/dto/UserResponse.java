package com.liverpool.orders.user.application.dto;

import com.liverpool.orders.user.domain.model.User;

public record UserResponse(
        String id,
        String fullName,
        String email,
        String street,
        String postalCode,
        String colony,
        String municipality,
        String state
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.id(),
                user.fullName(),
                user.email(),
                user.address().street(),
                user.address().postalCode(),
                user.address().colony(),
                user.address().municipality(),
                user.address().state()
        );
    }
}

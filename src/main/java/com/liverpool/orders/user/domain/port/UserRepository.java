package com.liverpool.orders.user.domain.port;

import com.liverpool.orders.user.domain.model.User;

import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(String id);
}

package com.liverpool.orders.user.infrastructure.persistence;

import com.liverpool.orders.user.domain.model.User;
import com.liverpool.orders.user.domain.port.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MongoUserRepositoryAdapter implements UserRepository {

    private final SpringDataUserRepository repository;

    @Override
    public User save(User user) {
        return repository.save(UserDocument.fromDomain(user)).toDomain();
    }

    @Override
    public Optional<User> findById(String id) {
        return repository.findById(id).map(UserDocument::toDomain);
    }
}

package com.liverpool.orders.user.application;

import com.liverpool.orders.shared.exception.UserNotFoundException;
import com.liverpool.orders.user.application.dto.CreateUserRequest;
import com.liverpool.orders.user.application.dto.UserResponse;
import com.liverpool.orders.user.domain.model.Address;
import com.liverpool.orders.user.domain.model.User;
import com.liverpool.orders.user.domain.port.GeoDataPort;
import com.liverpool.orders.user.domain.port.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final GeoDataPort geoDataPort;

    public UserService(UserRepository userRepository, GeoDataPort geoDataPort) {
        this.userRepository = userRepository;
        this.geoDataPort = geoDataPort;
    }

    public UserResponse create(CreateUserRequest request) {
        Address address = geoDataPort.enrichAddress(request.postalCode(), request.street());
        User user = new User(null, request.fullName(), request.email(), address);
        return UserResponse.from(userRepository.save(user));
    }

    public UserResponse findById(String id) {
        return userRepository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
    }
}

package com.courierflow.service;

import com.courierflow.model.User;
import com.courierflow.repository.UserRepository;
import com.sun.net.httpserver.HttpExchange;

import java.util.Optional;

public class AuthService {

    private final UserRepository userRepository;

    public AuthService() {
        this.userRepository = new UserRepository();
    }

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> authenticate(String email, String password) {
        if (email == null || password == null) return Optional.empty();

        Optional<User> optUser = userRepository.findByEmail(email.trim().toLowerCase());
        if (optUser.isPresent()) {
            User user = optUser.get();
            if (password.equals(user.getPassword())) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    public Optional<User> getUserFromExchange(HttpExchange exchange) {
        String userIdHeader = exchange.getRequestHeaders().getFirst("X-User-Id");
        if (userIdHeader != null && !userIdHeader.trim().isEmpty()) {
            try {
                int id = Integer.parseInt(userIdHeader.trim());
                return userRepository.findById(id);
            } catch (NumberFormatException ignored) {}
        }

        // Fallback: check email header
        String userEmailHeader = exchange.getRequestHeaders().getFirst("X-User-Email");
        if (userEmailHeader != null && !userEmailHeader.trim().isEmpty()) {
            return userRepository.findByEmail(userEmailHeader.trim().toLowerCase());
        }

        return Optional.empty();
    }
}

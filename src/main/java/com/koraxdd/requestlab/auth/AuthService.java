package com.koraxdd.requestlab.auth;

import com.koraxdd.requestlab.auth.dto.RegisterRequest;
import com.koraxdd.requestlab.common.exception.ResourceConflictException;
import com.koraxdd.requestlab.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public void register(RegisterRequest registerRequest) {
        userRepository.findByEmail(registerRequest.email()).ifPresent(user -> {
            throw new ResourceConflictException("Email already taken");
        });
    }
}

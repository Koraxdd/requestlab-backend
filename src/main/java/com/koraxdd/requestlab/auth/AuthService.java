package com.koraxdd.requestlab.auth;

import com.koraxdd.requestlab.auth.dto.RegisterRequest;
import com.koraxdd.requestlab.common.exception.ResourceConflictException;
import com.koraxdd.requestlab.user.User;
import com.koraxdd.requestlab.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(RegisterRequest registerRequest) {
        userRepository.findByEmail(registerRequest.email()).ifPresent(user -> {
            throw new ResourceConflictException("Email already taken");
        });

        String name = registerRequest.name().trim();
        String email = registerRequest.email().trim().toLowerCase(Locale.ROOT);
        String passwordHash = passwordEncoder.encode(registerRequest.password());

        userRepository.save(new User(name, email, passwordHash));
    }
}

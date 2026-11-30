package com.koraxdd.requestlab.auth;

import com.koraxdd.requestlab.auth.dto.JwtResponse;
import com.koraxdd.requestlab.auth.dto.LoginRequest;
import com.koraxdd.requestlab.auth.dto.LoginResult;
import com.koraxdd.requestlab.auth.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest registerRequest) {
        authService.register(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body("Account created");
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResult result = authService.login(loginRequest);
        JwtResponse response = new JwtResponse(result.accessToken());

        return ResponseEntity.ok(response);
    }
}

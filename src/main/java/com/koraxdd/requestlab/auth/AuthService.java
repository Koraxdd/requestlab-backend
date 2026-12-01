package com.koraxdd.requestlab.auth;

import com.koraxdd.requestlab.auth.dto.LoginRequest;
import com.koraxdd.requestlab.auth.dto.LoginResult;
import com.koraxdd.requestlab.auth.dto.RefreshResult;
import com.koraxdd.requestlab.auth.dto.RegisterRequest;
import com.koraxdd.requestlab.common.exception.EmailAlreadyTakenException;
import com.koraxdd.requestlab.security.JwtService;
import com.koraxdd.requestlab.security.RefreshToken;
import com.koraxdd.requestlab.security.RefreshTokenService;
import com.koraxdd.requestlab.user.CustomUserDetails;
import com.koraxdd.requestlab.user.User;
import com.koraxdd.requestlab.user.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
                       AuthenticationManager authenticationManager, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public void register(RegisterRequest registerRequest) {
        String email = registerRequest.email().trim().toLowerCase(Locale.ROOT);
        userRepository.findByEmail(email).ifPresent(user -> {
            throw new EmailAlreadyTakenException("Email already taken");
        });

        String name = registerRequest.name().trim();
        String passwordHash = passwordEncoder.encode(registerRequest.password());

        userRepository.save(new User(name, email, passwordHash));
    }

    public LoginResult login(LoginRequest loginRequest) {
        UsernamePasswordAuthenticationToken unauthenticatedToken = UsernamePasswordAuthenticationToken.unauthenticated(
                loginRequest.email(),
                loginRequest.password()
        );
        Authentication authentication = authenticationManager.authenticate(unauthenticatedToken);

        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = customUserDetails.getUser();

        String accessToken = jwtService.generateToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new LoginResult(accessToken, refreshToken);
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }

        refreshTokenService.revokeIfActive(refreshToken);
    }

    @Transactional
    public RefreshResult refreshAccessToken(String token) {
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(token);
        refreshTokenService.revokeRefreshToken(refreshToken);

        User user = refreshToken.getUser();
        String accessToken = jwtService.generateToken(user);
        String newRefreshToken = refreshTokenService.createRefreshToken(user);

        return new RefreshResult(accessToken, newRefreshToken);
    }
}

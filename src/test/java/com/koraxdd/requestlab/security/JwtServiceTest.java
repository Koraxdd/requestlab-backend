package com.koraxdd.requestlab.security;

import com.koraxdd.requestlab.user.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {
    private static final String TEST_SECRET = "JkKqK2c2ZhwqRs5BdKztrOLe18LsGGjjV1MqLr5B/Ec=";
    private final JwtService jwtService = new JwtService(TEST_SECRET);

    @Test
    void generateToken_returnsValidJwtToken() {
        User user = new User("Test", "test@test.com", "testhash");
        UUID userId = UUID.randomUUID();
        ReflectionTestUtils.setField(user, "id", userId);

        String token = jwtService.generateToken(user);

        assertThat(token).isNotNull();
        assertThat(token.split("\\.")).hasSize(3);

        Claims claims = jwtService.extractAllClaims(token);
        assertThat(claims.getSubject()).isEqualTo(userId.toString());
        assertThat(claims.getExpiration()).isInTheFuture();
    }
}

package com.koraxdd.requestlab.auth;

import com.koraxdd.requestlab.security.RefreshToken;
import com.koraxdd.requestlab.security.RefreshTokenRepository;
import com.koraxdd.requestlab.security.RefreshTokenService;
import com.koraxdd.requestlab.user.User;
import com.koraxdd.requestlab.user.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class AuthIntegrationTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    RefreshTokenRepository refreshTokenRepository;

    @Autowired
    RefreshTokenService refreshTokenService;

    @BeforeEach
    void cleanDatabase() {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void register_validRequest_savesUserAndReturns201() throws Exception {
        String body = """
                {"name":"Test","email":"test@test.com","password":"password123"}
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isCreated());

        User user = userRepository.findByEmail("test@test.com").orElseThrow();
        assertThat(user.getName()).isEqualTo("Test");
        assertThat(user.getPasswordHash()).isNotEqualTo("password123");
        assertThat(passwordEncoder.matches("password123", user.getPasswordHash())).isTrue();
    }

    @Test
    void register_duplicateEmail_returns409() throws Exception {
        String body1 = """
                {"name":"Test","email":"test@test.com","password":"password123"}
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body1))
                .andExpect(status().isCreated());

        String body2 = """
                {"name":"Test","email":"TEST@test.com","password":"password123"}
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body2))
                .andExpect(status().isConflict());
    }

    @Test
    void login_validCredentials_setsRefreshTokenCookieAndReturns200() throws Exception {
        userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));

        String body = """
                {"email":"test@test.com","password":"password123"}
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                                                   .contentType(MediaType.APPLICATION_JSON)
                                                   .content(body))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("refreshToken"))
                .andExpect(cookie().httpOnly("refreshToken", true))
                .andExpect(cookie().secure("refreshToken", true))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();

        String rawToken = result.getResponse().getCookie("refreshToken").getValue();
        assertThat(refreshTokenRepository.count()).isEqualTo(1);
        assertThat(refreshTokenRepository.findByTokenHash(refreshTokenService.hashToken(rawToken))).isPresent();
    }

    @Test
    void login_wrongPassword_returns401() throws Exception {
        userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));

        String body = """
                {"email":"test@test.com","password":"wrongpassword"}
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

        assertThat(refreshTokenRepository.count()).isEqualTo(0);
    }

    @Test
    void login_unknownEmail_returns401() throws Exception {
        String body = """
                {"email":"test@test.com","password":"password123"}
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

        assertThat(refreshTokenRepository.count()).isEqualTo(0);
    }

    @Test
    void logout_validCookie_revokesTokenAndClearsCookie() throws Exception {
        User user = userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));
        String rawToken = refreshTokenService.createRefreshToken(user);

        mockMvc.perform(post("/api/v1/auth/logout")
                                .cookie(
                                        new Cookie("XSRF-TOKEN", "test-csrf"),
                                        new Cookie("refreshToken", rawToken)
                                )
                                .header("X-XSRF-TOKEN", "test-csrf"))
                .andExpect(cookie().maxAge("refreshToken", 0))
                .andExpect(status().isNoContent());

        String tokenHash = refreshTokenService.hashToken(rawToken);
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash).orElseThrow();

        assertThat(refreshToken.isRevoked()).isTrue();
    }

    @Test
    void logout_withoutCookie_returns204() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout")
                                .cookie(new Cookie("XSRF-TOKEN", "test-csrf"))
                                .header("X-XSRF-TOKEN", "test-csrf"))
                .andExpect(status().isNoContent());
    }

    @Test
    void logout_withoutCsrf_returns403() throws Exception {
        User user = userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));
        String rawToken = refreshTokenService.createRefreshToken(user);

        mockMvc.perform(post("/api/v1/auth/logout")
                                .cookie(new Cookie("refreshToken", rawToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void refresh_validCookie_setsNewCookieAndRevokesPreviousToken() throws Exception {
        User user = userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));
        String oldToken = refreshTokenService.createRefreshToken(user);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/refresh")
                                                   .cookie(
                                                           new Cookie("XSRF-TOKEN", "test-csrf"),
                                                           new Cookie("refreshToken", oldToken)
                                                   )
                                                   .header("X-XSRF-TOKEN", "test-csrf"))
                .andExpect(cookie().exists("refreshToken"))
                .andExpect(cookie().httpOnly("refreshToken", true))
                .andExpect(cookie().secure("refreshToken", true))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(status().isOk())
                .andReturn();

        String newToken = result.getResponse().getCookie("refreshToken").getValue();
        String oldHash = refreshTokenService.hashToken(oldToken);
        String newHash = refreshTokenService.hashToken(newToken);
        RefreshToken oldRefresh = refreshTokenRepository.findByTokenHash(oldHash).orElseThrow();
        RefreshToken newRefresh = refreshTokenRepository.findByTokenHash(newHash).orElseThrow();

        assertThat(oldRefresh.isRevoked()).isTrue();
        assertThat(newRefresh.isRevoked()).isFalse();
    }

    @Test
    void refresh_withoutCsrf_returns403() throws Exception {
        User user = userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));
        String oldToken = refreshTokenService.createRefreshToken(user);

        mockMvc.perform(post("/api/v1/auth/refresh")
                                .cookie(new Cookie("refreshToken", oldToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void csrf_setsCookieAndReturns204() throws Exception {
        mockMvc.perform(get("/api/v1/auth/csrf"))
                .andExpect(status().isNoContent())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }
}

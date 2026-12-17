package com.koraxdd.requestlab.execute;

import com.koraxdd.requestlab.execute.dto.ExecuteRequest;
import com.koraxdd.requestlab.execute.enums.RequestMethod;
import com.koraxdd.requestlab.security.JwtService;
import com.koraxdd.requestlab.security.RefreshTokenRepository;
import com.koraxdd.requestlab.user.User;
import com.koraxdd.requestlab.user.UserRepository;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class ExecuteIntegrationTest {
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
    JwtService jwtService;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
        refreshTokenRepository.deleteAll();
    }

    @Test
    void execute_getRequest_returnsTargetResponse() throws Exception {
        String responseBody = """
                {"id":1,"title":"A sample post"}
                """;

        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext(
                "/posts/1", exchange -> {
                    byte[] responseBytes = responseBody.getBytes();

                    exchange.sendResponseHeaders(200, responseBytes.length);
                    exchange.getResponseBody().write(responseBytes);
                    exchange.close();
                }
        );
        server.start();

        try {
            User user = userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));
            String token = jwtService.generateToken(user);

            String url = "http://localhost:" + server.getAddress().getPort() + "/posts/1";
            String requestBody = """
                    {"method":"GET","url":"%s"}
                    """.formatted(url);

            mockMvc.perform(post("/api/v1/execute")
                                    .header("Authorization", "Bearer " + token)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.body").value(responseBody));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void execute_postRequest_savesBody() throws Exception {
        String responseBody = """
                {"id":"1","title":"A sample post"}
                """;
        String payload = """
                {"title":"A sample post","userId":"30"}
                """;

        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext(
                "/posts", exchange -> {
                    byte[] responseBytes = responseBody.getBytes();

                    exchange.sendResponseHeaders(200, responseBytes.length);
                    exchange.getResponseBody().write(responseBytes);
                    exchange.close();
                }
        );
        server.start();

        try {
            User user = userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));
            String token = jwtService.generateToken(user);

            String url = "http://localhost:" + server.getAddress().getPort() + "/posts";

            ExecuteRequest executeRequest = new ExecuteRequest(
                    RequestMethod.POST,
                    url,
                    Map.of("Content-Type", List.of("application/json")),
                    payload
            );
            String requestBody = new ObjectMapper().writeValueAsString(executeRequest);

            mockMvc.perform(post("/api/v1/execute")
                                    .header("Authorization", "Bearer " + token)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.body").value(responseBody));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void execute_invalidUrl_returns400() throws Exception {
        User user = userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));
        String token = jwtService.generateToken(user);

        String body = """
                {"method":"GET","url":"fakeurl"}
                """;

        mockMvc.perform(post("/api/v1/execute")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}

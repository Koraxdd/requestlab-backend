package com.koraxdd.requestlab.collection;

import com.koraxdd.requestlab.security.JwtService;
import com.koraxdd.requestlab.security.RefreshTokenRepository;
import com.koraxdd.requestlab.user.User;
import com.koraxdd.requestlab.user.UserRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class CollectionIntegrationTest {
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
    void collection_createAndList_createsNewCollectionAndListsThemAll() throws Exception {
        String body = """
                {"name": "demo"}
                """;

        User user = userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));
        String token = jwtService.generateToken(user);

        mockMvc.perform(post("/api/v1/collections")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("demo"));

        mockMvc.perform(get("/api/v1/collections")
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").value("demo"));
    }

    @Test
    void collection_createAndList_usersOnlySeeTheirOwnCollections() throws Exception {
        String body = """
                {"name": "demo"}
                """;

        User user1 = userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));
        String token1 = jwtService.generateToken(user1);

        User user2 = userRepository.save(new User(
                "Other Test",
                "other@test.com",
                passwordEncoder.encode("newpassword")
        ));
        String token2 = jwtService.generateToken(user2);

        mockMvc.perform(post("/api/v1/collections")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                                .header("Authorization", "Bearer " + token1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("demo"));

        mockMvc.perform(get("/api/v1/collections")
                                .header("Authorization", "Bearer " + token2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void collection_duplicateNames_returns409() throws Exception {
        String body = """
                {"name": "demo"}
                """;

        User user = userRepository.save(new User("Test", "test@test.com", passwordEncoder.encode("password123")));
        String token = jwtService.generateToken(user);

        mockMvc.perform(post("/api/v1/collections")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("demo"));

        mockMvc.perform(post("/api/v1/collections")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Collection with that name already exists"));
    }
}

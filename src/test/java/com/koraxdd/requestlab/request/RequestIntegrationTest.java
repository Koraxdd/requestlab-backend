package com.koraxdd.requestlab.request;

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
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class RequestIntegrationTest {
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

    @Autowired
    JsonMapper jsonMapper;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
        refreshTokenRepository.deleteAll();
    }

    @Test
    void request_saveAndList_savesNewRequestAndReadsBack() throws Exception {
        String collectionBody = """
                {"name": "demo"}
                """;

        String requestBody = """
                {"name": "testing","method": "POST","url": "http://localhost:8080/api/v1/collections","headers": [],"body": null}
                """;

        User user = createUser("Test", "test@test.com", "password123");
        String token = jwtService.generateToken(user);

        MvcResult collectionResult = mockMvc.perform(post("/api/v1/collections")
                                                             .contentType(MediaType.APPLICATION_JSON)
                                                             .content(collectionBody)
                                                             .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("demo"))
                .andReturn();

        String collectionId = jsonMapper.readTree(collectionResult.getResponse().getContentAsString()).get("id")
                .asString();

        MvcResult requestResult = mockMvc.perform(post("/api/v1/collections/" + collectionId + "/requests")
                                                          .contentType(MediaType.APPLICATION_JSON)
                                                          .content(requestBody)
                                                          .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.collectionId").value(collectionId))
                .andExpect(jsonPath("$.name").value("testing"))
                .andExpect(jsonPath("$.method").value("POST"))
                .andExpect(jsonPath("$.url").value("http://localhost:8080/api/v1/collections"))
                .andExpect(jsonPath("$.headers").isArray())
                .andExpect(jsonPath("$.headers.length()").value(0))
                .andExpect(jsonPath("$.body").isEmpty())
                .andReturn();

        String requestId = jsonMapper.readTree(requestResult.getResponse().getContentAsString()).get("id").asString();

        mockMvc.perform(get("/api/v1/requests/" + requestId)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(requestId))
                .andExpect(jsonPath("$.collectionId").value(collectionId))
                .andExpect(jsonPath("$.name").value("testing"))
                .andExpect(jsonPath("$.method").value("POST"))
                .andExpect(jsonPath("$.url").value("http://localhost:8080/api/v1/collections"))
                .andExpect(jsonPath("$.headers").isArray())
                .andExpect(jsonPath("$.headers.length()").value(0))
                .andExpect(jsonPath("$.body").isEmpty());
    }

    @Test
    void request_save_usersCanOnlySaveIntoTheirCollection() throws Exception {
        String collectionBody = """
                {"name": "demo"}
                """;

        String requestBody = """
                {"name": "testing","method": "POST","url": "http://localhost:8080/api/v1/collections","headers": [],"body": null}
                """;

        User user1 = createUser("Test", "test@test.com", "password123");
        String token1 = jwtService.generateToken(user1);

        User user2 = createUser("Other Test", "other@test.com", "newpassword");
        String token2 = jwtService.generateToken(user2);

        MvcResult collectionResult = mockMvc.perform(post("/api/v1/collections")
                                                             .contentType(MediaType.APPLICATION_JSON)
                                                             .content(collectionBody)
                                                             .header("Authorization", "Bearer " + token1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("demo"))
                .andReturn();

        String collectionId = jsonMapper.readTree(collectionResult.getResponse().getContentAsString()).get("id")
                .asString();

        mockMvc.perform(post("/api/v1/collections/" + collectionId + "/requests")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                                .header("Authorization", "Bearer " + token2))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Collection not found"));
    }

    @Test
    void request_read_usersCanOnlyReadTheirOwnRequests() throws Exception {
        String collectionBody = """
                {"name": "demo"}
                """;

        String requestBody = """
                {"name": "testing","method": "POST","url": "http://localhost:8080/api/v1/collections","headers": [],"body": null}
                """;

        User user1 = createUser("Test", "test@test.com", "password123");
        String token1 = jwtService.generateToken(user1);

        User user2 = createUser("Other Test", "other@test.com", "newpassword");
        String token2 = jwtService.generateToken(user2);

        MvcResult collectionResult = mockMvc.perform(post("/api/v1/collections")
                                                             .contentType(MediaType.APPLICATION_JSON)
                                                             .content(collectionBody)
                                                             .header("Authorization", "Bearer " + token1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("demo"))
                .andReturn();

        String collectionId = jsonMapper.readTree(collectionResult.getResponse().getContentAsString()).get("id")
                .asString();

        MvcResult requestResult = mockMvc.perform(post("/api/v1/collections/" + collectionId + "/requests")
                                                          .contentType(MediaType.APPLICATION_JSON)
                                                          .content(requestBody)
                                                          .header("Authorization", "Bearer " + token1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.collectionId").value(collectionId))
                .andExpect(jsonPath("$.name").value("testing"))
                .andExpect(jsonPath("$.method").value("POST"))
                .andExpect(jsonPath("$.url").value("http://localhost:8080/api/v1/collections"))
                .andExpect(jsonPath("$.headers").isArray())
                .andExpect(jsonPath("$.headers.length()").value(0))
                .andExpect(jsonPath("$.body").isEmpty())
                .andReturn();

        String requestId = jsonMapper.readTree(requestResult.getResponse().getContentAsString()).get("id").asString();

        mockMvc.perform(get("/api/v1/requests/" + requestId)
                                .header("Authorization", "Bearer " + token2))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Request not found"));
    }

    @Test
    void request_update_usersCanOnlyUpdateTheirOwnRequests() throws Exception {
        String collectionBody = """
                {"name": "demo"}
                """;

        String requestBody = """
                {"name": "testing","method": "POST","url": "http://localhost:8080/api/v1/collections","headers": [],"body": null}
                """;

        String updateRequestBody = """
                {"name": "updated","method": "GET","url": "http://localhost:8080/api/v1/collections","headers": [],"body": null}
                """;

        User user1 = createUser("Test", "test@test.com", "password123");
        String token1 = jwtService.generateToken(user1);

        User user2 = createUser("Other Test", "other@test.com", "newpassword");
        String token2 = jwtService.generateToken(user2);

        MvcResult collectionResult = mockMvc.perform(post("/api/v1/collections")
                                                             .contentType(MediaType.APPLICATION_JSON)
                                                             .content(collectionBody)
                                                             .header("Authorization", "Bearer " + token1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("demo"))
                .andReturn();

        String collectionId = jsonMapper.readTree(collectionResult.getResponse().getContentAsString()).get("id")
                .asString();

        MvcResult requestResult = mockMvc.perform(post("/api/v1/collections/" + collectionId + "/requests")
                                                          .contentType(MediaType.APPLICATION_JSON)
                                                          .content(requestBody)
                                                          .header("Authorization", "Bearer " + token1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.collectionId").value(collectionId))
                .andExpect(jsonPath("$.name").value("testing"))
                .andExpect(jsonPath("$.method").value("POST"))
                .andExpect(jsonPath("$.url").value("http://localhost:8080/api/v1/collections"))
                .andExpect(jsonPath("$.headers").isArray())
                .andExpect(jsonPath("$.headers.length()").value(0))
                .andExpect(jsonPath("$.body").isEmpty())
                .andReturn();

        String requestId = jsonMapper.readTree(requestResult.getResponse().getContentAsString()).get("id").asString();

        mockMvc.perform(put("/api/v1/requests/" + requestId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updateRequestBody)
                                .header("Authorization", "Bearer " + token2))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Request not found"));

        mockMvc.perform(get("/api/v1/requests/" + requestId)
                                .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(requestId))
                .andExpect(jsonPath("$.collectionId").value(collectionId))
                .andExpect(jsonPath("$.name").value("testing"))
                .andExpect(jsonPath("$.method").value("POST"))
                .andExpect(jsonPath("$.url").value("http://localhost:8080/api/v1/collections"))
                .andExpect(jsonPath("$.headers").isArray())
                .andExpect(jsonPath("$.headers.length()").value(0))
                .andExpect(jsonPath("$.body").isEmpty());
    }

    @Test
    void request_delete_usersCanOnlyDeleteTheirOwnRequests() throws Exception {
        String collectionBody = """
                {"name": "demo"}
                """;

        String requestBody = """
                {"name": "testing","method": "POST","url": "http://localhost:8080/api/v1/collections","headers": [],"body": null}
                """;

        User user1 = createUser("Test", "test@test.com", "password123");
        String token1 = jwtService.generateToken(user1);

        User user2 = createUser("Other Test", "other@test.com", "newpassword");
        String token2 = jwtService.generateToken(user2);

        MvcResult collectionResult = mockMvc.perform(post("/api/v1/collections")
                                                             .contentType(MediaType.APPLICATION_JSON)
                                                             .content(collectionBody)
                                                             .header("Authorization", "Bearer " + token1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("demo"))
                .andReturn();

        String collectionId = jsonMapper.readTree(collectionResult.getResponse().getContentAsString()).get("id")
                .asString();

        MvcResult requestResult = mockMvc.perform(post("/api/v1/collections/" + collectionId + "/requests")
                                                          .contentType(MediaType.APPLICATION_JSON)
                                                          .content(requestBody)
                                                          .header("Authorization", "Bearer " + token1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.collectionId").value(collectionId))
                .andExpect(jsonPath("$.name").value("testing"))
                .andExpect(jsonPath("$.method").value("POST"))
                .andExpect(jsonPath("$.url").value("http://localhost:8080/api/v1/collections"))
                .andExpect(jsonPath("$.headers").isArray())
                .andExpect(jsonPath("$.headers.length()").value(0))
                .andExpect(jsonPath("$.body").isEmpty())
                .andReturn();

        String requestId = jsonMapper.readTree(requestResult.getResponse().getContentAsString()).get("id").asString();

        mockMvc.perform(delete("/api/v1/requests/" + requestId)
                                .header("Authorization", "Bearer " + token2))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Request not found"));

        mockMvc.perform(get("/api/v1/requests/" + requestId)
                                .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(requestId))
                .andExpect(jsonPath("$.collectionId").value(collectionId))
                .andExpect(jsonPath("$.name").value("testing"))
                .andExpect(jsonPath("$.method").value("POST"))
                .andExpect(jsonPath("$.url").value("http://localhost:8080/api/v1/collections"))
                .andExpect(jsonPath("$.headers").isArray())
                .andExpect(jsonPath("$.headers.length()").value(0))
                .andExpect(jsonPath("$.body").isEmpty());
    }

    @Test
    void request_delete_deletingCollectionDeletesAllItsRequests() throws Exception {
        String collectionBody = """
                {"name": "demo"}
                """;

        String requestBody = """
                {"name": "testing","method": "POST","url": "http://localhost:8080/api/v1/collections","headers": [],"body": null}
                """;

        User user = createUser("Test", "test@test.com", "password123");
        String token = jwtService.generateToken(user);

        MvcResult collectionResult = mockMvc.perform(post("/api/v1/collections")
                                                             .contentType(MediaType.APPLICATION_JSON)
                                                             .content(collectionBody)
                                                             .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("demo"))
                .andReturn();

        String collectionId = jsonMapper.readTree(collectionResult.getResponse().getContentAsString()).get("id")
                .asString();

        MvcResult requestResult = mockMvc.perform(post("/api/v1/collections/" + collectionId + "/requests")
                                                          .contentType(MediaType.APPLICATION_JSON)
                                                          .content(requestBody)
                                                          .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.collectionId").value(collectionId))
                .andExpect(jsonPath("$.name").value("testing"))
                .andExpect(jsonPath("$.method").value("POST"))
                .andExpect(jsonPath("$.url").value("http://localhost:8080/api/v1/collections"))
                .andExpect(jsonPath("$.headers").isArray())
                .andExpect(jsonPath("$.headers.length()").value(0))
                .andExpect(jsonPath("$.body").isEmpty())
                .andReturn();

        String requestId = jsonMapper.readTree(requestResult.getResponse().getContentAsString()).get("id").asString();

        mockMvc.perform(delete("/api/v1/collections/" + collectionId)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/requests/" + requestId)
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Request not found"));
    }

    private User createUser(String name, String email, String password) {
        return userRepository.save(new User(name, email, passwordEncoder.encode(password)));
    }
}

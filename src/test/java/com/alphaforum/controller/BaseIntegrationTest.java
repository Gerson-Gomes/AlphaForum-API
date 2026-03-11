package com.alphaforum.controller;

import com.alphaforum.dto.AuthResponse;
import com.alphaforum.dto.RegisterRequest;
import com.alphaforum.entity.Role;
import com.alphaforum.entity.User;
import com.alphaforum.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    private Flyway flyway;

    @BeforeEach
    void cleanDatabase() {
        flyway.clean();
        flyway.migrate();
    }

    protected String registerAndGetToken(String username, String email, String password) throws Exception {
        RegisterRequest request = new RegisterRequest(username, email, password, username + " Display");

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();

        AuthResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), AuthResponse.class);
        return response.getToken();
    }

    protected String registerAdminAndGetToken(String username, String email, String password) throws Exception {
        String token = registerAndGetToken(username, email, password);
        User user = userRepository.findByUsername(username).orElseThrow();
        user.setRole(Role.ADMIN);
        userRepository.save(user);
        return token;
    }

    protected String registerModeratorAndGetToken(String username, String email, String password) throws Exception {
        String token = registerAndGetToken(username, email, password);
        User user = userRepository.findByUsername(username).orElseThrow();
        user.setRole(Role.MODERATOR);
        userRepository.save(user);
        return token;
    }
}

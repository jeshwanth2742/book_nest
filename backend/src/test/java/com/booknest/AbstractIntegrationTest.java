package com.booknest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Base class for backend integration tests. Boots the full Spring context
 * against the in-memory H2 "test" profile (see application-test.properties)
 * so no external MySQL instance is required to run `./mvnw test`.
 *
 * DataSeeder runs automatically in this context too, so the seeded dev
 * accounts (user@booknest.local / admin@booknest.local) and 100+ books are
 * already present before each test class runs.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    protected final ObjectMapper objectMapper = new ObjectMapper();

    /** Logs in with the seeded demo user and returns a ready-to-use Bearer token. */
    protected String loginAsUser() throws Exception {
        return login("user@booknest.local", "User@123");
    }

    protected String loginAsAdmin() throws Exception {
        return login("admin@booknest.local", "Admin@123");
    }

    protected String login(String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(new java.util.HashMap<>() {{
            put("email", email);
            put("password", password);
        }});

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        JsonNode tokenNode = json.get("token");
        if (tokenNode == null) {
            throw new IllegalStateException("Login failed, response was: " + result.getResponse().getContentAsString());
        }
        return "Bearer " + tokenNode.asText();
    }

    // Prevents JUnit from complaining this abstract class has no tests.
    @Test
    void contextLoads() {
    }
}

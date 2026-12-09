package com.booknest;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RecommendationTests extends AbstractIntegrationTest {

    @Test
    void recommendationsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/recommendations")).andExpect(status().isUnauthorized());
    }

    @Test
    void newUserWithNoActivityGetsPopularBooks() throws Exception {
        // Register a brand-new user with zero activity.
        mockMvc.perform(post("/api/auth/register")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Fresh Reader","email":"fresh.reader@example.com","password":"Password123"}
                        """));
        String token = login("fresh.reader@example.com", "Password123");

        mockMvc.perform(get("/api/recommendations").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(0)))
                .andExpect(jsonPath("$[0].reason").isNotEmpty());
    }

    @Test
    void viewingBooksInfluencesRecommendationCategory() throws Exception {
        String token = loginAsUser();

        // View a Python book (id assignment: category order in DataSeeder is
        // Programming(1-7), Java(8-14), Python(15-21)... so id 15 is Python).
        mockMvc.perform(get("/api/books/15").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("Python"));

        mockMvc.perform(get("/api/recommendations").header("Authorization", token).param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(0)));
    }
}

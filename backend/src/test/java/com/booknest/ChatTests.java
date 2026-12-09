package com.booknest;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ChatTests extends AbstractIntegrationTest {

    @Test
    void chatRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Find beginner Java books under 500"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void chatFallsBackGracefullyWithoutGeminiKeyAndReturnsRealBooks() throws Exception {
        String token = loginAsUser();

        mockMvc.perform(post("/api/chat")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Find beginner Java books under 900"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aiGenerated").value(false))
                .andExpect(jsonPath("$.reply").value(org.hamcrest.Matchers.containsString("AI service is currently unavailable")))
                .andExpect(jsonPath("$.books").isArray());
    }

    @Test
    void chatHandlesRecommendationIntent() throws Exception {
        String token = loginAsUser();

        mockMvc.perform(post("/api/chat")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"What should I read next?"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").isNotEmpty());
    }

    @Test
    void chatRejectsBlankMessage() throws Exception {
        String token = loginAsUser();

        mockMvc.perform(post("/api/chat")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":""}
                                """))
                .andExpect(status().isBadRequest());
    }
}

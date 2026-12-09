package com.booknest;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthenticationTests extends AbstractIntegrationTest {

    @Test
    void registerCreatesNewUserAndReturnsToken() throws Exception {
        String body = """
                {"name":"Test Reader","email":"test.reader@example.com","password":"Password123"}
                """;

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("test.reader@example.com"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void registerWithDuplicateEmailFails() throws Exception {
        String body = """
                {"name":"Demo User","email":"user@booknest.local","password":"Password123"}
                """;

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void loginWithSeededUserSucceeds() throws Exception {
        String body = """
                {"email":"user@booknest.local","password":"User@123"}
                """;

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void loginWithSeededAdminSucceeds() throws Exception {
        String body = """
                {"email":"admin@booknest.local","password":"Admin@123"}
                """;

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void loginWithWrongPasswordFails() throws Exception {
        String body = """
                {"email":"user@booknest.local","password":"WrongPassword"}
                """;

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerWithInvalidEmailFailsValidation() throws Exception {
        String body = """
                {"name":"Bad Email","email":"not-an-email","password":"Password123"}
                """;

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
}

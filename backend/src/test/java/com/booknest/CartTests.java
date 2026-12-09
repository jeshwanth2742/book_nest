package com.booknest;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CartTests extends AbstractIntegrationTest {

    @Test
    void addUpdateAndRemoveCartItem() throws Exception {
        String token = loginAsUser();

        // Add book id 2 to cart with quantity 1
        mockMvc.perform(post("/api/cart")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId":2,"quantity":1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].book.id").value(2))
                .andExpect(jsonPath("$[0].quantity").value(1));

        // Update quantity to 3
        mockMvc.perform(put("/api/cart/2")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity":3}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].quantity").value(3));

        // Get cart
        mockMvc.perform(get("/api/cart").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Remove
        mockMvc.perform(delete("/api/cart/2").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void cartRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/cart")).andExpect(status().isUnauthorized());
    }
}

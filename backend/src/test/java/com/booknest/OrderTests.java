package com.booknest;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderTests extends AbstractIntegrationTest {

    @Test
    void checkoutFailsWithEmptyCart() throws Exception {
        String token = loginAsUser();

        mockMvc.perform(post("/api/orders/checkout").header("Authorization", token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addToCartThenCheckoutCreatesOrderAndClearsCart() throws Exception {
        String token = loginAsUser();

        mockMvc.perform(post("/api/cart")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId":3,"quantity":2}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/orders/checkout").header("Authorization", token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].quantity").value(2));

        // Cart should now be empty
        mockMvc.perform(get("/api/cart").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        // Order should show up in order history
        mockMvc.perform(get("/api/orders").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
    }
}

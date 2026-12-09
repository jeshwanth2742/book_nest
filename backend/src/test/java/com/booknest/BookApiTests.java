package com.booknest;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BookApiTests extends AbstractIntegrationTest {

    @Test
    void listingReturnsAtLeast100SeededBooks() throws Exception {
        mockMvc.perform(get("/api/books").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(100)));
    }

    @Test
    void searchByQueryFindsJavaBooks() throws Exception {
        mockMvc.perform(get("/api/books").param("query", "Java").param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(org.hamcrest.Matchers.greaterThan(0)));
    }

    @Test
    void categoryFilterReturnsOnlyThatCategory() throws Exception {
        mockMvc.perform(get("/api/books/category/Python").param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].category").value("Python"));
    }

    @Test
    void priceRangeFilterIsRespected() throws Exception {
        mockMvc.perform(get("/api/books").param("maxPrice", "400").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].price").value(
                        org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.lessThanOrEqualTo(400.0))));
    }

    @Test
    void getByIdReturnsBookDetails() throws Exception {
        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").isNotEmpty());
    }

    @Test
    void getByIdWithUnknownIdReturns404() throws Exception {
        mockMvc.perform(get("/api/books/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void healthEndpointReportsUp() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}

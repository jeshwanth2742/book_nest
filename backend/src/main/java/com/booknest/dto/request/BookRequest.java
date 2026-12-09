package com.booknest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class BookRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String author;

    @NotBlank
    private String category;

    private List<String> tags;

    private String description;

    @NotNull
    @Positive
    private BigDecimal price;

    private Double rating;

    private String difficultyLevel;

    private String coverImage;
}

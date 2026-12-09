package com.booknest.dto.response;

import com.booknest.entity.Book;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class BookMapper {

    private BookMapper() {
    }

    public static BookDTO toDto(Book book) {
        if (book == null) {
            return null;
        }
        return BookDTO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .category(book.getCategory())
                .tags(splitTags(book.getTags()))
                .description(book.getDescription())
                .price(book.getPrice())
                .rating(book.getRating())
                .difficultyLevel(book.getDifficultyLevel())
                .coverImage(book.getCoverImage())
                .build();
    }

    public static List<String> splitTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public static String joinTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return "";
        }
        return String.join(",", tags);
    }
}

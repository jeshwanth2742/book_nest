package com.booknest.service;

import com.booknest.dto.response.BookMapper;
import com.booknest.dto.response.RecommendationDTO;
import com.booknest.entity.ActivityType;
import com.booknest.entity.Book;
import com.booknest.entity.UserActivity;
import com.booknest.repository.BookRepository;
import com.booknest.repository.UserActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Simple, explainable scoring-based recommendation engine (NOT machine learning).
 *
 * Scoring weights (applied per candidate book, summed):
 *   same category (overall top interest)      +30
 *   matching tag                              +10 each
 *   same author as one previously interacted  +15
 *   similar difficulty level                  +10
 *   high rating (>= 4.5)                      +5
 *   category previously viewed                +20
 *   category previously purchased             +25
 *
 * Already-purchased books are excluded. Users with no activity get popular
 * (highest-rated) books instead.
 */
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private static final double HIGH_RATING_THRESHOLD = 4.5;

    private final UserActivityRepository userActivityRepository;
    private final BookRepository bookRepository;

    @Transactional(readOnly = true)
    public List<RecommendationDTO> getRecommendations(Long userId, int limit) {
        List<UserActivity> activities = userActivityRepository.findByUserIdOrderByCreatedAtDesc(
                userId, org.springframework.data.domain.Pageable.unpaged());

        if (activities.isEmpty()) {
            return popularBooks(limit, "Popular and highly rated on BookNest.");
        }

        Set<Long> purchasedBookIds = new HashSet<>();
        Set<String> viewedCategories = new HashSet<>();
        Set<String> purchasedCategories = new HashSet<>();
        Set<String> interactedTags = new HashSet<>();
        Set<String> interactedAuthors = new HashSet<>();
        Map<String, Integer> categoryFrequency = new HashMap<>();
        Map<String, Integer> difficultyFrequency = new HashMap<>();

        for (UserActivity activity : activities) {
            Book book = activity.getBook();
            categoryFrequency.merge(book.getCategory(), 1, Integer::sum);
            if (book.getDifficultyLevel() != null) {
                difficultyFrequency.merge(book.getDifficultyLevel(), 1, Integer::sum);
            }
            interactedTags.addAll(BookMapper.splitTags(book.getTags()));
            interactedAuthors.add(book.getAuthor());

            switch (activity.getActivityType()) {
                case VIEWED -> viewedCategories.add(book.getCategory());
                case PURCHASED -> {
                    purchasedCategories.add(book.getCategory());
                    purchasedBookIds.add(book.getId());
                }
                default -> {
                }
            }
        }

        String topCategory = categoryFrequency.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        String preferredDifficulty = difficultyFrequency.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        List<Book> candidates = bookRepository.findAll().stream()
                .filter(b -> !purchasedBookIds.contains(b.getId()))
                .toList();

        List<RecommendationDTO> scored = new ArrayList<>();
        for (Book book : candidates) {
            List<String> bookTags = BookMapper.splitTags(book.getTags());
            int score = 0;

            boolean sameCategory = topCategory != null && topCategory.equalsIgnoreCase(book.getCategory());
            if (sameCategory) {
                score += 30;
            }

            long tagMatches = bookTags.stream().filter(interactedTags::contains).count();
            score += (int) (tagMatches * 10);

            boolean sameAuthor = interactedAuthors.contains(book.getAuthor());
            if (sameAuthor) {
                score += 15;
            }

            boolean similarDifficulty = preferredDifficulty != null
                    && preferredDifficulty.equalsIgnoreCase(book.getDifficultyLevel());
            if (similarDifficulty) {
                score += 10;
            }

            boolean highRating = book.getRating() != null && book.getRating() >= HIGH_RATING_THRESHOLD;
            if (highRating) {
                score += 5;
            }

            boolean viewedCategoryMatch = viewedCategories.contains(book.getCategory());
            if (viewedCategoryMatch) {
                score += 20;
            }

            boolean purchasedCategoryMatch = purchasedCategories.contains(book.getCategory());
            if (purchasedCategoryMatch) {
                score += 25;
            }

            if (score <= 0) {
                continue; // don't recommend books with zero relevance signal
            }

            String reason = buildReason(book, purchasedCategoryMatch, viewedCategoryMatch, sameCategory,
                    tagMatches, sameAuthor, highRating);

            scored.add(RecommendationDTO.builder()
                    .book(BookMapper.toDto(book))
                    .score(score)
                    .reason(reason)
                    .build());
        }

        List<RecommendationDTO> top = scored.stream()
                .sorted(Comparator.comparingInt(RecommendationDTO::getScore).reversed())
                .limit(limit)
                .collect(Collectors.toList());

        if (top.isEmpty()) {
            return popularBooks(limit, "Popular and highly rated on BookNest.");
        }
        return top;
    }

    private String buildReason(Book book, boolean purchasedCategoryMatch, boolean viewedCategoryMatch,
                                boolean sameCategory, long tagMatches, boolean sameAuthor, boolean highRating) {
        if (purchasedCategoryMatch) {
            return "Recommended because you've purchased " + book.getCategory() + " books before.";
        }
        if (viewedCategoryMatch || sameCategory) {
            return "Recommended because you frequently explore " + book.getCategory() + " books.";
        }
        if (tagMatches > 0) {
            return "Recommended based on topics you've shown interest in.";
        }
        if (sameAuthor) {
            return "Recommended because you've read other books by " + book.getAuthor() + ".";
        }
        if (highRating) {
            return "Highly rated by other BookNest readers.";
        }
        return "Recommended for you based on your BookNest activity.";
    }

    private List<RecommendationDTO> popularBooks(int limit, String reason) {
        return bookRepository.findTop20ByOrderByRatingDesc().stream()
                .limit(limit)
                .map(book -> RecommendationDTO.builder()
                        .book(BookMapper.toDto(book))
                        .score(0)
                        .reason(reason)
                        .build())
                .toList();
    }
}

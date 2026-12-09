package com.booknest.service;

import com.booknest.dto.response.BookDTO;
import com.booknest.dto.response.BookMapper;
import com.booknest.dto.response.ChatResponse;
import com.booknest.dto.response.RecommendationDTO;
import com.booknest.entity.Book;
import com.booknest.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * BookNest AI's brain. Flow (matches the spec exactly):
 *   user message -> extract intent/criteria -> query real MySQL books ->
 *   send matched books + user context to Gemini -> Gemini writes the reply ->
 *   controller returns natural response + the real book results.
 *
 * Gemini is NEVER allowed to invent inventory: the prompt only ever contains
 * books that were actually returned by BookRepository, and if Gemini is
 * unavailable the fallback response is built directly from that same list.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private static final String[] CATEGORIES = {
            "Programming", "Java", "Python", "Web Development", "Database", "AI",
            "Machine Learning", "Data Science", "Cloud", "Cybersecurity", "DevOps",
            "Software Engineering", "Fiction", "Mystery", "Fantasy", "Self Development", "Business",
    };

    private static final Pattern MAX_PRICE_PATTERN =
            Pattern.compile("(?:under|below|less than|cheaper than)\\s*(?:₹|rs\\.?|inr)?\\s*(\\d+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern MIN_PRICE_PATTERN =
            Pattern.compile("(?:above|over|more than)\\s*(?:₹|rs\\.?|inr)?\\s*(\\d+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern RECOMMEND_PATTERN =
            Pattern.compile("recommend|what should i read|suggest something|suggest a book|based on my interest", Pattern.CASE_INSENSITIVE);
    private static final Pattern HIGH_RATED_PATTERN =
            Pattern.compile("highly rated|top rated|best rated|highest rated|well rated", Pattern.CASE_INSENSITIVE);

    private final BookRepository bookRepository;
    private final RecommendationService recommendationService;
    private final GeminiService geminiService;

    @Transactional(readOnly = true)
    public ChatResponse chat(Long userId, String rawMessage) {
        String message = rawMessage.trim();

        String category = extractCategory(message);
        String difficulty = extractDifficulty(message);
        BigDecimal maxPrice = extractPrice(message, MAX_PRICE_PATTERN);
        BigDecimal minPrice = extractPrice(message, MIN_PRICE_PATTERN);
        boolean wantsHighRated = HIGH_RATED_PATTERN.matcher(message).find();
        boolean wantsRecommendation = RECOMMEND_PATTERN.matcher(message).find()
                && category == null && difficulty == null && maxPrice == null && minPrice == null;

        List<Book> matches;
        String intentSummary;

        if (wantsRecommendation) {
            List<RecommendationDTO> recs = recommendationService.getRecommendations(userId, 5);
            matches = recs.stream().map(r -> bookRepository.findById(r.getBook().getId()).orElse(null))
                    .filter(java.util.Objects::nonNull)
                    .collect(Collectors.toList());
            intentSummary = "a personalized recommendation";
        } else {
            Sort sort = wantsHighRated ? Sort.by(Sort.Direction.DESC, "rating") : Sort.by(Sort.Direction.DESC, "rating");
            PageRequest pageRequest = PageRequest.of(0, 5, sort);
            String freeTextQuery = (category == null) ? extractFreeTextQuery(message) : null;

            matches = bookRepository.search(freeTextQuery, category, minPrice, maxPrice, difficulty, pageRequest)
                    .getContent();
            intentSummary = describeIntent(category, difficulty, maxPrice, minPrice, wantsHighRated);
        }

        List<BookDTO> bookDTOs = matches.stream().map(BookMapper::toDto).collect(Collectors.toList());

        Optional<String> aiReply = geminiService.generateReply(buildPrompt(message, intentSummary, matches));

        if (aiReply.isPresent()) {
            return ChatResponse.builder().reply(aiReply.get()).books(bookDTOs).aiGenerated(true).build();
        }

        return ChatResponse.builder()
                .reply(buildFallbackReply(matches))
                .books(bookDTOs)
                .aiGenerated(false)
                .build();
    }

    // -------------------------------------------------------------------
    // Intent extraction (simple keyword/regex based - no ML, fully explainable)
    // -------------------------------------------------------------------

    private String extractCategory(String message) {
        for (String category : CATEGORIES) {
            Pattern p = Pattern.compile("\\b" + Pattern.quote(category) + "\\b", Pattern.CASE_INSENSITIVE);
            if (p.matcher(message).find()) {
                return category;
            }
        }
        return null;
    }

    private String extractDifficulty(String message) {
        String lower = message.toLowerCase(Locale.ROOT);
        if (lower.contains("beginner") || lower.contains("basic") || lower.contains("introductory") || lower.contains("intro ")) {
            return "Beginner";
        }
        if (lower.contains("intermediate")) {
            return "Intermediate";
        }
        if (lower.contains("advanced") || lower.contains("expert")) {
            return "Advanced";
        }
        return null;
    }

    private BigDecimal extractPrice(String message, Pattern pattern) {
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            try {
                return new BigDecimal(matcher.group(1));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    /** Falls back to a loose free-text search using whatever the user typed, minus common filler words. */
    private String extractFreeTextQuery(String message) {
        String cleaned = message.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\b(find|show|me|books?|please|the|a|an|for|some|under|below|over|above|"
                        + "with|about|on|in|of|highly|rated|top|best|recommend|recommendation|suggest)\\b", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return cleaned.isBlank() ? null : cleaned;
    }

    private String describeIntent(String category, String difficulty, BigDecimal maxPrice, BigDecimal minPrice, boolean highRated) {
        StringBuilder sb = new StringBuilder("a catalogue search");
        if (category != null) sb.append(" in ").append(category);
        if (difficulty != null) sb.append(" at ").append(difficulty).append(" level");
        if (maxPrice != null) sb.append(" under ₹").append(maxPrice);
        if (minPrice != null) sb.append(" above ₹").append(minPrice);
        if (highRated) sb.append(", prioritizing highly rated books");
        return sb.toString();
    }

    // -------------------------------------------------------------------
    // Gemini prompt + fallback construction
    // -------------------------------------------------------------------

    private String buildPrompt(String userMessage, String intentSummary, List<Book> matches) {
        String context = matches.isEmpty()
                ? "(no matching books were found in the BookNest catalogue for this request)"
                : matches.stream()
                    .map(b -> String.format("- \"%s\" by %s | category: %s | ₹%s | rating %.1f | %s level",
                            b.getTitle(), b.getAuthor(), b.getCategory(), b.getPrice(), b.getRating(), b.getDifficultyLevel()))
                    .collect(Collectors.joining("\n"));

        return """
                You are "BookNest AI", the friendly in-app assistant for the BookNest online bookstore.
                A user sent this message: "%s"
                We interpreted this as: %s.

                Here is the REAL, up-to-date list of matching books from the BookNest catalogue database.
                You must ONLY reference books from this list - never invent titles, authors, or prices that
                are not listed below. If the list is empty, say so honestly and suggest browsing the catalogue.

                Matching books:
                %s

                Write a short, warm, natural-language reply (2-4 sentences) that helps the user based on the
                list above. Do not use markdown formatting.
                """.formatted(userMessage, intentSummary, context);
    }

    private String buildFallbackReply(List<Book> matches) {
        StringBuilder sb = new StringBuilder("AI service is currently unavailable. I can still help you browse the BookNest catalogue.");
        if (!matches.isEmpty()) {
            String titles = matches.stream().map(Book::getTitle).limit(5).collect(Collectors.joining(", "));
            sb.append(" Here are some real matches from our catalogue: ").append(titles).append(".");
        } else {
            sb.append(" I couldn't find an exact match for that - try browsing by category instead.");
        }
        return sb.toString();
    }
}

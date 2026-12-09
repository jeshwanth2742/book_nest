package com.booknest.service;

import com.booknest.entity.ActivityType;
import com.booknest.entity.Book;
import com.booknest.entity.User;
import com.booknest.entity.UserActivity;
import com.booknest.repository.UserActivityRepository;
import com.booknest.repository.UserRepository;
import com.booknest.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Central place that records {@link UserActivity} rows. Kept intentionally
 * small/dumb: callers decide *when* an activity happened, this just persists it.
 */
@Service
@RequiredArgsConstructor
public class ActivityService {

    private final UserActivityRepository userActivityRepository;
    private final UserRepository userRepository;

    public void record(Long userId, Book book, ActivityType type) {
        record(userId, book, type, null);
    }

    public void record(Long userId, Book book, ActivityType type, Double ratingValue) {
        if (userId == null || book == null) {
            return;
        }
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return;
        }
        UserActivity activity = UserActivity.builder()
                .user(user)
                .book(book)
                .activityType(type)
                .ratingValue(ratingValue)
                .build();
        userActivityRepository.save(activity);
    }

    /** Returns the currently authenticated user's id, or empty if the request is anonymous. */
    public Optional<Long> currentUserIdIfAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            return Optional.empty();
        }
        return Optional.of(details.getId());
    }
}

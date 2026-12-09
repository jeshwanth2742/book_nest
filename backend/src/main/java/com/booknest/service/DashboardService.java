package com.booknest.service;

import com.booknest.dto.response.BookMapper;
import com.booknest.dto.response.DashboardSummaryDTO;
import com.booknest.entity.ActivityType;
import com.booknest.entity.User;
import com.booknest.entity.UserActivity;
import com.booknest.repository.OrderRepository;
import com.booknest.repository.UserActivityRepository;
import com.booknest.repository.UserRepository;
import com.booknest.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final UserActivityRepository userActivityRepository;
    private final WishlistRepository wishlistRepository;
    private final OrderRepository orderRepository;
    private final RecommendationService recommendationService;

    @Transactional(readOnly = true)
    public DashboardSummaryDTO getSummary(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();

        long booksViewed = userActivityRepository.countByUserIdAndActivityType(userId, ActivityType.VIEWED);
        long booksSaved = wishlistRepository.findByUserId(userId).size();
        long totalOrders = orderRepository.countByUserId(userId);

        List<Object[]> topCategories = userActivityRepository.topCategoriesByActivity(
                userId, List.of(ActivityType.VIEWED, ActivityType.PURCHASED, ActivityType.WISHLISTED));
        String topCategory = topCategories.isEmpty() ? "Not enough activity yet" : (String) topCategories.get(0)[0];

        List<UserActivity> recentViews = userActivityRepository.findByUserIdOrderByCreatedAtDesc(
                userId, PageRequest.of(0, 20));

        Set<Long> seen = new LinkedHashSet<>();
        List<com.booknest.dto.response.BookDTO> continueExploring = recentViews.stream()
                .filter(a -> a.getActivityType() == ActivityType.VIEWED)
                .filter(a -> seen.add(a.getBook().getId()))
                .limit(6)
                .map(a -> BookMapper.toDto(a.getBook()))
                .toList();

        return DashboardSummaryDTO.builder()
                .userName(user.getName())
                .booksViewed(booksViewed)
                .booksSaved(booksSaved)
                .totalOrders(totalOrders)
                .topCategory(topCategory)
                .continueExploring(continueExploring)
                .personalizedForYou(recommendationService.getRecommendations(userId, 6))
                .build();
    }
}

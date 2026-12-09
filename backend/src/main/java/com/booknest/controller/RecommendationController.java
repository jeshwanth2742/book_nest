package com.booknest.controller;

import com.booknest.dto.response.RecommendationDTO;
import com.booknest.security.CustomUserDetails;
import com.booknest.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/api/recommendations")
    public List<RecommendationDTO> getRecommendations(@AuthenticationPrincipal CustomUserDetails principal,
                                                        @RequestParam(defaultValue = "8") int limit) {
        return recommendationService.getRecommendations(principal.getId(), limit);
    }
}

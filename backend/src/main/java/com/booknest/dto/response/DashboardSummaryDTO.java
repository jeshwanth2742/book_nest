package com.booknest.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryDTO {
    private String userName;
    private long booksViewed;
    private long booksSaved;
    private long totalOrders;
    private String topCategory;
    private List<BookDTO> continueExploring; // recently viewed books
    private List<RecommendationDTO> personalizedForYou;
}

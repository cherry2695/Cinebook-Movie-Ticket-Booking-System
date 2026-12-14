package com.cinebook.dto.review;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class MovieReviewSummaryDto {
    private Long movieId;
    private double averageRating;
    private long totalReviews;
    private List<ReviewDto> reviews;
}

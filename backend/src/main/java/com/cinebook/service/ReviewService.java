package com.cinebook.service;

import com.cinebook.dto.review.MovieReviewSummaryDto;
import com.cinebook.dto.review.ReviewDto;
import com.cinebook.dto.review.ReviewRequest;
import com.cinebook.entity.Movie;
import com.cinebook.entity.Review;
import com.cinebook.entity.User;
import com.cinebook.exception.ConflictException;
import com.cinebook.exception.ResourceNotFoundException;
import com.cinebook.repository.MovieRepository;
import com.cinebook.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieRepository movieRepository;
    private final AuthService authService;

    @Transactional(readOnly = true)
    public MovieReviewSummaryDto getMovieReviews(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie not found with ID: " + movieId);
        }
        List<Review> reviews = reviewRepository.findByMovieIdWithUser(movieId);
        Double avg = reviewRepository.findAverageRatingByMovieId(movieId);
        double roundedAvg = avg == null ? 0.0 : BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP).doubleValue();

        return MovieReviewSummaryDto.builder()
                .movieId(movieId)
                .averageRating(roundedAvg)
                .totalReviews(reviews.size())
                .reviews(reviews.stream().map(ReviewService::toDto).toList())
                .build();
    }

    @Transactional
    public ReviewDto createReview(ReviewRequest request) {
        User user = authService.getAuthenticatedUserEntity();
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with ID: " + request.getMovieId()));

        if (reviewRepository.existsByUserIdAndMovieId(user.getId(), movie.getId())) {
            throw new ConflictException("You have already submitted a review for this movie.");
        }

        Review review = Review.builder()
                .user(user)
                .movie(movie)
                .rating(request.getRating())
                .comment(request.getComment().trim())
                .build();
        review = reviewRepository.save(review);
        return toDto(review);
    }

    public static ReviewDto toDto(Review r) {
        return ReviewDto.builder()
                .id(r.getId())
                .movieId(r.getMovie().getId())
                .userId(r.getUser().getId())
                .userName(r.getUser().getFullName())
                .rating(r.getRating())
                .comment(r.getComment())
                .createdAt(r.getCreatedAt())
                .build();
    }
}

package com.cinebook.controller;

import com.cinebook.dto.review.MovieReviewSummaryDto;
import com.cinebook.dto.review.ReviewDto;
import com.cinebook.dto.review.ReviewRequest;
import com.cinebook.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Movie ratings and written reviews APIs")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "List reviews and average rating for a movie")
    public ResponseEntity<MovieReviewSummaryDto> getReviewsForMovie(@PathVariable Long movieId) {
        return ResponseEntity.ok(reviewService.getMovieReviews(movieId));
    }

    @PostMapping
    @Operation(summary = "Submit a movie rating (1-5) and review (one per user per movie)")
    public ResponseEntity<ReviewDto> submitReview(@Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.createReview(request));
    }
}

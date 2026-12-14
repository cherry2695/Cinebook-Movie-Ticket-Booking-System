package com.cinebook.controller;

import com.cinebook.dto.common.PageResponse;
import com.cinebook.dto.movie.MovieDto;
import com.cinebook.entity.enums.MovieStatus;
import com.cinebook.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
@Tag(name = "Movies", description = "Movie discovery, city-wise filtering, sorting, and details APIs")
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    @Operation(summary = "List movies with pagination, sorting, and multi-facet filters")
    public ResponseEntity<PageResponse<MovieDto>> getMovies(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) MovieStatus status,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String certification,
            @RequestParam(required = false) String format,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Long theatreId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "rating") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(
                movieService.getMovies(
                        query, status, genre, language, certification, format, minRating, cityId, theatreId, date, sortBy, sortDir, page, size
                )
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full movie details including cast, crew, languages, and genres")
    public ResponseEntity<MovieDto> getMovie(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    @GetMapping("/now-showing")
    @Operation(summary = "Get currently screening movies, optionally filtered by cityId or city name")
    public ResponseEntity<List<MovieDto>> getNowShowing(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) String city
    ) {
        return ResponseEntity.ok(movieService.getNowShowing(cityId, city));
    }

    @GetMapping("/coming-soon")
    @Operation(summary = "Get verified upcoming movies")
    public ResponseEntity<List<MovieDto>> getComingSoon() {
        return ResponseEntity.ok(movieService.getComingSoon());
    }

    @GetMapping("/search")
    @Operation(summary = "Search and filter movies by title, genre, language, actor, or format")
    public ResponseEntity<PageResponse<MovieDto>> searchMovies(
            @RequestParam(required = false, name = "q") String q,
            @RequestParam(required = false) MovieStatus status,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String certification,
            @RequestParam(required = false) String format,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Long theatreId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "rating") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(
                movieService.getMovies(
                        q, status, genre, language, certification, format, minRating, cityId, theatreId, date, sortBy, sortDir, page, size
                )
        );
    }
}

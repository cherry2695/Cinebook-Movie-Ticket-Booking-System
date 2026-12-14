package com.cinebook.controller;

import com.cinebook.dto.admin.AdminDashboardDto;
import com.cinebook.dto.auth.UserDto;
import com.cinebook.dto.booking.BookingDto;
import com.cinebook.dto.common.PageResponse;
import com.cinebook.dto.movie.MovieDto;
import com.cinebook.dto.movie.MovieRequest;
import com.cinebook.dto.show.ShowDto;
import com.cinebook.dto.show.ShowRequest;
import com.cinebook.dto.theatre.ScreenDto;
import com.cinebook.dto.theatre.ScreenRequest;
import com.cinebook.dto.theatre.TheatreDto;
import com.cinebook.dto.theatre.TheatreRequest;
import com.cinebook.entity.User;
import com.cinebook.entity.enums.BookingStatus;
import com.cinebook.entity.enums.MovieStatus;
import com.cinebook.exception.BadRequestException;
import com.cinebook.exception.ResourceNotFoundException;
import com.cinebook.repository.UserRepository;
import com.cinebook.security.SecurityUtils;
import com.cinebook.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Platform management and analytics APIs (ADMIN role required)")
public class AdminController {

    private final MovieService movieService;
    private final TheatreService theatreService;
    private final ShowService showService;
    private final BookingService bookingService;
    private final AdminAnalyticsService analyticsService;
    private final UserRepository userRepository;
    private final TmdbService tmdbService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get database-backed platform analytics for admin dashboard")
    public ResponseEntity<AdminDashboardDto> getDashboard() {
        return ResponseEntity.ok(analyticsService.getDashboardStats());
    }

    // --- Movies ---
    @PostMapping("/movies")
    @Operation(summary = "Create a new movie")
    public ResponseEntity<MovieDto> createMovie(@Valid @RequestBody MovieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.createMovie(request));
    }

    @PutMapping("/movies/{id}")
    @Operation(summary = "Update an existing movie")
    public ResponseEntity<MovieDto> updateMovie(@PathVariable Long id, @Valid @RequestBody MovieRequest request) {
        return ResponseEntity.ok(movieService.updateMovie(id, request));
    }

    @PatchMapping("/movies/{id}/status")
    @Operation(summary = "Update movie status (NOW_SHOWING / COMING_SOON)")
    public ResponseEntity<MovieDto> updateMovieStatus(@PathVariable Long id, @RequestParam MovieStatus status) {
        return ResponseEntity.ok(movieService.updateMovieStatus(id, status));
    }

    @DeleteMapping("/movies/{id}")
    @Operation(summary = "Delete a movie when no active shows exist")
    public ResponseEntity<Map<String, String>> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.ok(Map.of("message", "Movie deleted successfully."));
    }

    @PostMapping("/movies/sync-tmdb")
    @Operation(summary = "Enrich movies from TMDB API when TMDB_API_KEY is configured")
    public ResponseEntity<Map<String, Object>> syncTmdb() {
        return ResponseEntity.ok(tmdbService.enrichMoviesFromTmdb());
    }

    // --- Theatres & Screens ---
    @GetMapping("/theatres")
    @Operation(summary = "List all theatres with screens for admin management")
    public ResponseEntity<List<TheatreDto>> getAllTheatres() {
        return ResponseEntity.ok(theatreService.getAllTheatresForAdmin());
    }

    @PostMapping("/theatres")
    @Operation(summary = "Create a new theatre")
    public ResponseEntity<TheatreDto> createTheatre(@Valid @RequestBody TheatreRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(theatreService.createTheatre(request));
    }

    @PutMapping("/theatres/{id}")
    @Operation(summary = "Update an existing theatre")
    public ResponseEntity<TheatreDto> updateTheatre(@PathVariable Long id, @Valid @RequestBody TheatreRequest request) {
        return ResponseEntity.ok(theatreService.updateTheatre(id, request));
    }

    @DeleteMapping("/theatres/{id}")
    @Operation(summary = "Delete a theatre when no active shows exist")
    public ResponseEntity<Map<String, String>> deleteTheatre(@PathVariable Long id) {
        theatreService.deleteTheatre(id);
        return ResponseEntity.ok(Map.of("message", "Theatre deleted successfully."));
    }

    @PostMapping("/theatres/{theatreId}/screens")
    @Operation(summary = "Add a screen and configure its seat layout")
    public ResponseEntity<ScreenDto> addScreen(
            @PathVariable Long theatreId,
            @Valid @RequestBody ScreenRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(theatreService.addScreen(theatreId, request));
    }

    @PutMapping("/screens/{screenId}")
    @Operation(summary = "Update screen details and seat layout")
    public ResponseEntity<ScreenDto> updateScreen(
            @PathVariable Long screenId,
            @Valid @RequestBody ScreenRequest request
    ) {
        return ResponseEntity.ok(theatreService.updateScreen(screenId, request));
    }

    // --- Shows ---
    @GetMapping("/shows")
    @Operation(summary = "List all scheduled shows")
    public ResponseEntity<List<ShowDto>> getAllShows() {
        return ResponseEntity.ok(showService.getAllShowsForAdmin());
    }

    @PostMapping("/shows")
    @Operation(summary = "Schedule a new showtime with overlap protection")
    public ResponseEntity<ShowDto> createShow(@Valid @RequestBody ShowRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(showService.createShow(request));
    }

    @PutMapping("/shows/{id}")
    @Operation(summary = "Update an existing showtime")
    public ResponseEntity<ShowDto> updateShow(@PathVariable Long id, @Valid @RequestBody ShowRequest request) {
        return ResponseEntity.ok(showService.updateShow(id, request));
    }

    @DeleteMapping("/shows/{id}")
    @Operation(summary = "Cancel a scheduled show")
    public ResponseEntity<Map<String, String>> cancelShow(@PathVariable Long id) {
        showService.cancelShow(id);
        return ResponseEntity.ok(Map.of("message", "Show cancelled successfully."));
    }

    // --- Bookings ---
    @GetMapping("/bookings")
    @Operation(summary = "List and filter all bookings")
    public ResponseEntity<PageResponse<BookingDto>> getBookings(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(bookingService.getAllBookingsForAdmin(search, status, page, size));
    }

    // --- Users ---
    @GetMapping("/users")
    @Operation(summary = "List and search registered users")
    public ResponseEntity<PageResponse<UserDto>> getUsers(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var pageResult = userRepository.searchUsers(
                        search,
                        PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "createdAt"))
                )
                .map(AuthService::toUserDto);
        return ResponseEntity.ok(PageResponse.from(pageResult));
    }

    @PatchMapping("/users/{id}/toggle-active")
    @Operation(summary = "Activate or deactivate a user account")
    public ResponseEntity<UserDto> toggleUserActive(@PathVariable Long id) {
        if (SecurityUtils.getCurrentUserId().equals(id)) {
            throw new BadRequestException("You cannot deactivate your own admin account.");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        user.setActive(!Boolean.TRUE.equals(user.getActive()));
        user = userRepository.save(user);
        return ResponseEntity.ok(AuthService.toUserDto(user));
    }
}

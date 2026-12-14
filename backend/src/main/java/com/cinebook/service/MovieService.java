package com.cinebook.service;

import com.cinebook.dto.common.PageResponse;
import com.cinebook.dto.movie.MovieDto;
import com.cinebook.dto.movie.MovieRequest;
import com.cinebook.entity.Movie;
import com.cinebook.entity.enums.MovieStatus;
import com.cinebook.entity.enums.ShowStatus;
import com.cinebook.exception.ConflictException;
import com.cinebook.exception.ResourceNotFoundException;
import com.cinebook.repository.MovieRepository;
import com.cinebook.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MovieService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("rating", "releaseDate", "title", "createdAt");

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;

    @Transactional(readOnly = true)
    public PageResponse<MovieDto> getMovies(
            String query,
            MovieStatus status,
            String genre,
            String language,
            String certification,
            String sortBy,
            String sortDir,
            int page,
            int size
    ) {
        String safeSort = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "rating";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(direction, safeSort));
        Page<MovieDto> result = movieRepository.searchAndFilter(query, status, genre, language, certification, pageable)
                .map(MovieService::toDto);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public MovieDto getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with ID: " + id));
        return toDto(movie);
    }

    @Transactional(readOnly = true)
    public List<MovieDto> getNowShowing() {
        return movieRepository.findByStatusOrderByRatingDesc(MovieStatus.NOW_SHOWING)
                .stream()
                .map(MovieService::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MovieDto> getComingSoon() {
        return movieRepository.findByStatusOrderByRatingDesc(MovieStatus.COMING_SOON)
                .stream()
                .map(MovieService::toDto)
                .toList();
    }

    @Transactional
    public MovieDto createMovie(MovieRequest request) {
        Movie movie = Movie.builder()
                .title(request.getTitle().trim())
                .description(request.getDescription().trim())
                .posterUrl(request.getPosterUrl().trim())
                .bannerUrl(request.getBannerUrl().trim())
                .genre(request.getGenre().trim())
                .language(request.getLanguage().trim())
                .durationMinutes(request.getDurationMinutes())
                .releaseDate(request.getReleaseDate())
                .certification(request.getCertification().trim().toUpperCase())
                .director(request.getDirector().trim())
                .castMembers(request.getCastMembers().trim())
                .rating(request.getRating())
                .trailerUrl(request.getTrailerUrl() != null ? request.getTrailerUrl().trim() : null)
                .status(request.getStatus())
                .build();
        return toDto(movieRepository.save(movie));
    }

    @Transactional
    public MovieDto updateMovie(Long id, MovieRequest request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with ID: " + id));
        movie.setTitle(request.getTitle().trim());
        movie.setDescription(request.getDescription().trim());
        movie.setPosterUrl(request.getPosterUrl().trim());
        movie.setBannerUrl(request.getBannerUrl().trim());
        movie.setGenre(request.getGenre().trim());
        movie.setLanguage(request.getLanguage().trim());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setCertification(request.getCertification().trim().toUpperCase());
        movie.setDirector(request.getDirector().trim());
        movie.setCastMembers(request.getCastMembers().trim());
        movie.setRating(request.getRating());
        movie.setTrailerUrl(request.getTrailerUrl() != null ? request.getTrailerUrl().trim() : null);
        movie.setStatus(request.getStatus());
        return toDto(movieRepository.save(movie));
    }

    @Transactional
    public MovieDto updateMovieStatus(Long id, MovieStatus status) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with ID: " + id));
        movie.setStatus(status);
        return toDto(movieRepository.save(movie));
    }

    @Transactional
    public void deleteMovie(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with ID: " + id));
        if (showRepository.existsByMovieIdAndStatus(id, ShowStatus.ACTIVE)) {
            throw new ConflictException("Cannot delete movie while active shows exist. Cancel its shows first.");
        }
        movieRepository.delete(movie);
    }

    public static MovieDto toDto(Movie m) {
        return MovieDto.builder()
                .id(m.getId())
                .title(m.getTitle())
                .description(m.getDescription())
                .posterUrl(m.getPosterUrl())
                .bannerUrl(m.getBannerUrl())
                .genre(m.getGenre())
                .language(m.getLanguage())
                .durationMinutes(m.getDurationMinutes())
                .releaseDate(m.getReleaseDate())
                .certification(m.getCertification())
                .director(m.getDirector())
                .castMembers(m.getCastMembers())
                .rating(m.getRating())
                .trailerUrl(m.getTrailerUrl())
                .status(m.getStatus())
                .build();
    }
}

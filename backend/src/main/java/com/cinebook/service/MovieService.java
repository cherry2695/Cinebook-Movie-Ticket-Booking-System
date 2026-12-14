package com.cinebook.service;

import com.cinebook.dto.common.PageResponse;
import com.cinebook.dto.movie.MovieDto;
import com.cinebook.dto.movie.MovieRequest;
import com.cinebook.entity.Movie;
import com.cinebook.entity.MovieCast;
import com.cinebook.entity.MovieCrew;
import com.cinebook.entity.MovieGenre;
import com.cinebook.entity.MovieLanguage;
import com.cinebook.entity.enums.MovieStatus;
import com.cinebook.entity.enums.ShowStatus;
import com.cinebook.exception.ConflictException;
import com.cinebook.exception.ResourceNotFoundException;
import com.cinebook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MovieService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("rating", "releaseDate", "title", "createdAt");

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final MovieLanguageRepository movieLanguageRepository;
    private final MovieGenreRepository movieGenreRepository;
    private final MovieCastRepository movieCastRepository;
    private final MovieCrewRepository movieCrewRepository;

    @Transactional(readOnly = true)
    public PageResponse<MovieDto> getMovies(
            String query,
            MovieStatus status,
            String genre,
            String language,
            String certification,
            String format,
            BigDecimal minRating,
            Long cityId,
            Long theatreId,
            LocalDate date,
            String sortBy,
            String sortDir,
            int page,
            int size
    ) {
        String safeSort = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "rating";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(direction, safeSort));
        Page<MovieDto> result = movieRepository
                .searchAndFilter(query, status, genre, language, certification, format, minRating, cityId, theatreId, date, pageable)
                .map(m -> toDto(m, false));
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public MovieDto getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with ID: " + id));
        return toDto(movie, true);
    }

    @Transactional(readOnly = true)
    public List<MovieDto> getNowShowing(Long cityId, String cityName) {
        List<Movie> list = (cityId != null || (cityName != null && !cityName.isBlank()))
                ? movieRepository.findNowShowingByCity(cityId, cityName != null ? cityName.trim() : null, LocalDate.now())
                : movieRepository.findByStatusOrderByRatingDesc(MovieStatus.NOW_SHOWING);
        return list.stream().map(m -> toDto(m, false)).toList();
    }

    @Transactional(readOnly = true)
    public List<MovieDto> getComingSoon() {
        return movieRepository.findByStatusOrderByRatingDesc(MovieStatus.COMING_SOON)
                .stream()
                .map(m -> toDto(m, false))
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
                .ratingSource(request.getRatingSource())
                .votesLabel(request.getVotesLabel())
                .formatsSupported(request.getFormatsSupported() != null ? request.getFormatsSupported() : "2D")
                .tmdbId(request.getTmdbId())
                .sourceName(request.getSourceName() != null ? request.getSourceName() : "Admin Verified Entry")
                .lastUpdatedAt(LocalDateTime.now())
                .trailerUrl(request.getTrailerUrl() != null ? request.getTrailerUrl().trim() : null)
                .status(request.getStatus())
                .build();
        movie = movieRepository.save(movie);
        syncMovieMetadataTables(movie);
        return toDto(movie, true);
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
        movie.setRatingSource(request.getRatingSource());
        movie.setVotesLabel(request.getVotesLabel());
        if (request.getFormatsSupported() != null) {
            movie.setFormatsSupported(request.getFormatsSupported());
        }
        movie.setTmdbId(request.getTmdbId());
        if (request.getSourceName() != null) {
            movie.setSourceName(request.getSourceName());
        }
        movie.setLastUpdatedAt(LocalDateTime.now());
        movie.setTrailerUrl(request.getTrailerUrl() != null ? request.getTrailerUrl().trim() : null);
        movie.setStatus(request.getStatus());
        movie = movieRepository.save(movie);
        return toDto(movie, true);
    }

    @Transactional
    public MovieDto updateMovieStatus(Long id, MovieStatus status) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with ID: " + id));
        movie.setStatus(status);
        movie.setLastUpdatedAt(LocalDateTime.now());
        return toDto(movieRepository.save(movie), true);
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

    public void syncMovieMetadataTables(Movie movie) {
        if (movieLanguageRepository.findByMovieId(movie.getId()).isEmpty()) {
            for (String lang : movie.getLanguage().split(",")) {
                String clean = lang.trim();
                if (!clean.isEmpty()) {
                    movieLanguageRepository.save(MovieLanguage.builder().movie(movie).languageName(clean).build());
                }
            }
        }
        if (movieGenreRepository.findByMovieId(movie.getId()).isEmpty()) {
            for (String g : movie.getGenre().split("[/,]")) {
                String clean = g.trim();
                if (!clean.isEmpty()) {
                    movieGenreRepository.save(MovieGenre.builder().movie(movie).genreName(clean).build());
                }
            }
        }
        if (movieCastRepository.findByMovieIdOrderBySortOrderAsc(movie.getId()).isEmpty()) {
            int order = 0;
            for (String actor : movie.getCastMembers().split(",")) {
                String clean = actor.trim();
                if (!clean.isEmpty()) {
                    movieCastRepository.save(MovieCast.builder()
                            .movie(movie)
                            .actorName(clean)
                            .roleName("Lead Cast")
                            .sortOrder(order++)
                            .build());
                }
            }
        }
        if (movieCrewRepository.findByMovieIdOrderBySortOrderAsc(movie.getId()).isEmpty()) {
            int order = 0;
            for (String dir : movie.getDirector().split(",")) {
                String clean = dir.trim();
                if (!clean.isEmpty()) {
                    movieCrewRepository.save(MovieCrew.builder()
                            .movie(movie)
                            .memberName(clean)
                            .roleTitle("Director")
                            .sortOrder(order++)
                            .build());
                }
            }
        }
    }

    public MovieDto toDto(Movie m, boolean includeCredits) {
        List<String> languages = includeCredits
                ? movieLanguageRepository.findByMovieId(m.getId()).stream().map(MovieLanguage::getLanguageName).toList()
                : null;
        List<String> genres = includeCredits
                ? movieGenreRepository.findByMovieId(m.getId()).stream().map(MovieGenre::getGenreName).toList()
                : null;
        List<MovieDto.CastMemberDto> cast = includeCredits
                ? movieCastRepository.findByMovieIdOrderBySortOrderAsc(m.getId()).stream()
                        .map(c -> MovieDto.CastMemberDto.builder()
                                .actorName(c.getActorName())
                                .roleName(c.getRoleName())
                                .avatarUrl(c.getAvatarUrl())
                                .build())
                        .toList()
                : null;
        List<MovieDto.CrewMemberDto> crew = includeCredits
                ? movieCrewRepository.findByMovieIdOrderBySortOrderAsc(m.getId()).stream()
                        .map(c -> MovieDto.CrewMemberDto.builder()
                                .memberName(c.getMemberName())
                                .roleTitle(c.getRoleTitle())
                                .avatarUrl(c.getAvatarUrl())
                                .build())
                        .toList()
                : null;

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
                .ratingSource(m.getRatingSource())
                .votesLabel(m.getVotesLabel())
                .formatsSupported(m.getFormatsSupported())
                .tmdbId(m.getTmdbId())
                .sourceName(m.getSourceName())
                .lastUpdatedAt(m.getLastUpdatedAt())
                .trailerUrl(m.getTrailerUrl())
                .status(m.getStatus())
                .languages(languages)
                .genres(genres)
                .cast(cast)
                .crew(crew)
                .build();
    }

    public static MovieDto toSimpleDto(Movie m) {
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
                .ratingSource(m.getRatingSource())
                .votesLabel(m.getVotesLabel())
                .formatsSupported(m.getFormatsSupported())
                .tmdbId(m.getTmdbId())
                .sourceName(m.getSourceName())
                .lastUpdatedAt(m.getLastUpdatedAt())
                .trailerUrl(m.getTrailerUrl())
                .status(m.getStatus())
                .build();
    }
}

package com.cinebook.controller;

import com.cinebook.dto.common.GlobalSearchResponse;
import com.cinebook.dto.movie.MovieDto;
import com.cinebook.dto.theatre.TheatreDto;
import com.cinebook.entity.Movie;
import com.cinebook.repository.MovieRepository;
import com.cinebook.repository.TheatreRepository;
import com.cinebook.service.MovieService;
import com.cinebook.service.TheatreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Global Search", description = "Search across movies, theatres, actors, and languages")
public class SearchController {

    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final TheatreService theatreService;

    @GetMapping
    @Operation(summary = "Global search across movies, theatres, actors, and languages")
    public ResponseEntity<GlobalSearchResponse> globalSearch(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Long cityId
    ) {
        String term = q.trim().toLowerCase();
        List<Movie> allMovies = movieRepository.findAll();
        List<MovieDto> matchedMovies = allMovies.stream()
                .filter(m -> term.isEmpty()
                        || m.getTitle().toLowerCase().contains(term)
                        || m.getLanguage().toLowerCase().contains(term)
                        || m.getGenre().toLowerCase().contains(term)
                        || m.getCastMembers().toLowerCase().contains(term)
                        || m.getDirector().toLowerCase().contains(term))
                .map(MovieService::toSimpleDto)
                .toList();

        List<TheatreDto> matchedTheatres = theatreRepository.findAllActiveWithCity().stream()
                .filter(t -> cityId == null || t.getCity().getId().equals(cityId))
                .filter(t -> term.isEmpty()
                        || t.getName().toLowerCase().contains(term)
                        || t.getAddress().toLowerCase().contains(term)
                        || t.getCity().getName().toLowerCase().contains(term))
                .map(t -> theatreService.toDto(t, false))
                .toList();

        Set<String> matchedLanguages = new LinkedHashSet<>();
        Set<String> matchedActors = new LinkedHashSet<>();
        if (!term.isEmpty()) {
            for (Movie m : allMovies) {
                for (String lang : m.getLanguage().split(",")) {
                    String clean = lang.trim();
                    if (clean.toLowerCase().contains(term)) {
                        matchedLanguages.add(clean);
                    }
                }
                for (String actor : m.getCastMembers().split(",")) {
                    String clean = actor.trim();
                    if (clean.toLowerCase().contains(term)) {
                        matchedActors.add(clean);
                    }
                }
            }
        }

        return ResponseEntity.ok(GlobalSearchResponse.builder()
                .movies(matchedMovies)
                .theatres(matchedTheatres)
                .matchedLanguages(List.copyOf(matchedLanguages))
                .matchedActors(List.copyOf(matchedActors))
                .build());
    }
}

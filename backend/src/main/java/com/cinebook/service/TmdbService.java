package com.cinebook.service;

import com.cinebook.entity.ListingSource;
import com.cinebook.entity.Movie;
import com.cinebook.repository.ListingSourceRepository;
import com.cinebook.repository.MovieRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TmdbService {

    private final MovieRepository movieRepository;
    private final ListingSourceRepository listingSourceRepository;

    @Value("${cinebook.tmdb.api-key:}")
    private String tmdbApiKey;

    public boolean isConfigured() {
        return tmdbApiKey != null && !tmdbApiKey.isBlank();
    }

    public Map<String, Object> enrichMoviesFromTmdb() {
        if (!isConfigured()) {
            return Map.of(
                    "configured", false,
                    "updatedCount", 0,
                    "message", "TMDB_API_KEY is not configured. Using verified BookMyShow baseline metadata and local artwork."
            );
        }

        RestClient client = RestClient.create("https://api.themoviedb.org/3");
        int updated = 0;

        for (Movie movie : movieRepository.findAll()) {
            try {
                JsonNode res = client.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/search/movie")
                                .queryParam("api_key", tmdbApiKey)
                                .queryParam("query", movie.getTitle())
                                .build())
                        .retrieve()
                        .body(JsonNode.class);

                if (res != null && res.has("results") && res.get("results").size() > 0) {
                    JsonNode first = res.get("results").get(0);
                    if (first.has("id")) {
                        movie.setTmdbId(first.get("id").asLong());
                    }
                    if (first.hasNonNull("poster_path") && !first.get("poster_path").asText().isBlank()) {
                        movie.setPosterUrl("https://image.tmdb.org/t/p/w500" + first.get("poster_path").asText());
                    }
                    if (first.hasNonNull("backdrop_path") && !first.get("backdrop_path").asText().isBlank()) {
                        movie.setBannerUrl("https://image.tmdb.org/t/p/w1280" + first.get("backdrop_path").asText());
                    }
                    movie.setLastUpdatedAt(LocalDateTime.now());
                    movieRepository.save(movie);
                    updated++;
                }
            } catch (Exception ex) {
                log.warn("TMDB lookup failed for {}: {}", movie.getTitle(), ex.getMessage());
            }
        }

        listingSourceRepository.save(ListingSource.builder()
                .sourceName("TMDB API v3")
                .entityType("MOVIES")
                .notes("Metadata & artwork enrichment executed; updated " + updated + " movies.")
                .lastSyncedAt(LocalDateTime.now())
                .status("SUCCESS")
                .build());

        return Map.of(
                "configured", true,
                "updatedCount", updated,
                "message", "TMDB enrichment completed for " + updated + " movies."
        );
    }
}

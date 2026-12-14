package com.cinebook.dto.common;

import com.cinebook.dto.movie.MovieDto;
import com.cinebook.dto.theatre.TheatreDto;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class GlobalSearchResponse {
    private List<MovieDto> movies;
    private List<TheatreDto> theatres;
    private List<String> matchedLanguages;
    private List<String> matchedActors;
}

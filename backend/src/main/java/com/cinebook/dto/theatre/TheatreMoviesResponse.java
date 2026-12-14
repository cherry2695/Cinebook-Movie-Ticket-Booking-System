package com.cinebook.dto.theatre;

import com.cinebook.dto.movie.MovieDto;
import com.cinebook.dto.show.ShowDto;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TheatreMoviesResponse {
    private TheatreDto theatre;
    private List<MovieWithShowsDto> movies;

    @Data
    @Builder
    public static class MovieWithShowsDto {
        private MovieDto movie;
        private List<ShowDto> shows;
    }
}

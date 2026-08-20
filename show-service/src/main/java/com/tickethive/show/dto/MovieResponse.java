package com.tickethive.show.dto;

import com.tickethive.show.domain.Movie;

import java.util.UUID;

public record MovieResponse(
        UUID id,
        String title,
        String language,
        Integer durationMinutes,
        String posterUrl
) {
    public static MovieResponse from(Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getLanguage(),
                movie.getDurationMinutes(),
                movie.getPosterUrl()
        );
    }
}

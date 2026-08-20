package com.tickethive.show.dto;

import com.tickethive.show.domain.Show;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ShowResponse(
        UUID id,
        UUID movieId,
        String movieTitle,
        String screenName,
        Instant startAt,
        BigDecimal price
) {
    public static ShowResponse from(Show show, String movieTitle) {
        return new ShowResponse(
                show.getId(),
                show.getMovieId(),
                movieTitle,
                show.getScreenName(),
                show.getStartAt(),
                show.getPrice()
        );
    }
}

package com.tickethive.show.service;

import com.tickethive.show.cache.CacheKeys;
import com.tickethive.show.cache.RedisCacheAside;
import com.tickethive.show.dto.SeatResponse;
import com.tickethive.show.dto.ShowResponse;
import com.tickethive.show.exception.NotFoundException;
import com.tickethive.show.repo.MovieRepository;
import com.tickethive.show.repo.SeatRepository;
import com.tickethive.show.repo.ShowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ShowQueryService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final SeatRepository seatRepository;
    private final RedisCacheAside cache;

    public ShowQueryService(
            ShowRepository showRepository,
            MovieRepository movieRepository,
            SeatRepository seatRepository,
            RedisCacheAside cache
    ) {
        this.showRepository = showRepository;
        this.movieRepository = movieRepository;
        this.seatRepository = seatRepository;
        this.cache = cache;
    }

    @Transactional(readOnly = true)
    public ShowResponse getShow(UUID showId) {
        return cache.getOrLoad(CacheKeys.show(showId), ShowResponse.class, () -> {
            var show = showRepository.findById(showId)
                    .orElseThrow(() -> new NotFoundException("Show not found: " + showId));
            String title = movieRepository.findById(show.getMovieId()).map(m -> m.getTitle()).orElse("");
            return ShowResponse.from(show, title);
        });
    }

    @Transactional(readOnly = true)
    public List<SeatResponse> listSeats(UUID showId) {
        showRepository.findById(showId)
                .orElseThrow(() -> new NotFoundException("Show not found: " + showId));
        return cache.getOrLoadList(CacheKeys.seats(showId), SeatResponse.class, () ->
                seatRepository.findByShowIdOrderByRowLabelAscNumberAsc(showId).stream()
                        .map(SeatResponse::from)
                        .toList());
    }
}

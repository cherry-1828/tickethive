package com.tickethive.show.service;

import com.tickethive.show.cache.CacheKeys;
import com.tickethive.show.cache.RedisCacheAside;
import com.tickethive.show.domain.Movie;
import com.tickethive.show.domain.Seat;
import com.tickethive.show.domain.SeatStatus;
import com.tickethive.show.domain.Show;
import com.tickethive.show.dto.CreateMovieRequest;
import com.tickethive.show.dto.CreateShowRequest;
import com.tickethive.show.dto.MovieResponse;
import com.tickethive.show.dto.ShowResponse;
import com.tickethive.show.dto.UpdateMovieRequest;
import com.tickethive.show.exception.ConflictException;
import com.tickethive.show.exception.NotFoundException;
import com.tickethive.show.repo.MovieRepository;
import com.tickethive.show.repo.SeatRepository;
import com.tickethive.show.repo.ShowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AdminCatalogService {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final RedisCacheAside cache;

    public AdminCatalogService(
            MovieRepository movieRepository,
            ShowRepository showRepository,
            SeatRepository seatRepository,
            RedisCacheAside cache
    ) {
        this.movieRepository = movieRepository;
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
        this.cache = cache;
    }

    @Transactional
    public MovieResponse createMovie(CreateMovieRequest request) {
        if (movieRepository.existsByTitleIgnoreCaseAndLanguageIgnoreCase(request.title().trim(), request.language().trim())) {
            throw new ConflictException("A movie with this title and language already exists");
        }
        Instant now = Instant.now();
        Movie movie = new Movie();
        movie.setTitle(request.title().trim());
        movie.setLanguage(request.language().trim());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setPosterUrl(blankToNull(request.posterUrl()));
        movie.setCreatedAt(now);
        movie.setUpdatedAt(now);
        Movie saved = movieRepository.save(movie);
        cache.evictAfterCommit(CacheKeys.movies());
        return MovieResponse.from(saved);
    }

    @Transactional
    public MovieResponse updateMovie(UUID movieId, UpdateMovieRequest request) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new NotFoundException("Movie not found: " + movieId));
        if (movieRepository.existsByTitleIgnoreCaseAndLanguageIgnoreCaseAndIdNot(
                request.title().trim(), request.language().trim(), movieId)) {
            throw new ConflictException("A movie with this title and language already exists");
        }
        movie.setTitle(request.title().trim());
        movie.setLanguage(request.language().trim());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setPosterUrl(blankToNull(request.posterUrl()));
        movie.setUpdatedAt(Instant.now());
        Movie saved = movieRepository.save(movie);
        cache.evictAfterCommit(CacheKeys.movies(), CacheKeys.movieShows(movieId));
        showRepository.findByMovieIdOrderByStartAtAsc(movieId)
                .forEach(show -> cache.evictAfterCommit(CacheKeys.show(show.getId())));
        return MovieResponse.from(saved);
    }

    @Transactional
    public void deleteMovie(UUID movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new NotFoundException("Movie not found: " + movieId));
        List<Show> shows = showRepository.findByMovieIdOrderByStartAtAsc(movieId);
        List<UUID> showIds = shows.stream().map(Show::getId).toList();
        if (!showIds.isEmpty() && seatRepository.existsByShowIdInAndStatus(showIds, SeatStatus.BOOKED)) {
            throw new ConflictException("Cannot delete a movie that already has confirmed seats");
        }
        movieRepository.delete(movie);
        cache.evictAfterCommit(CacheKeys.movies(), CacheKeys.movieShows(movieId));
        showIds.forEach(showId -> cache.evictAfterCommit(CacheKeys.show(showId), CacheKeys.seats(showId)));
    }

    @Transactional
    public ShowResponse createShow(UUID movieId, CreateShowRequest request) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new NotFoundException("Movie not found: " + movieId));
        Show show = new Show();
        show.setMovieId(movieId);
        show.setScreenName(request.screenName().trim());
        show.setStartAt(request.startAt());
        show.setPrice(request.price());
        Show saved = showRepository.saveAndFlush(show);
        seatRepository.saveAll(defaultSeats(saved.getId()));
        cache.evictAfterCommit(CacheKeys.movieShows(movieId), CacheKeys.show(saved.getId()), CacheKeys.seats(saved.getId()));
        return ShowResponse.from(saved, movie.getTitle());
    }

    private List<Seat> defaultSeats(UUID showId) {
        List<Seat> seats = new ArrayList<>();
        for (String row : List.of("A", "B")) {
            for (int number = 1; number <= 6; number++) {
                Seat seat = new Seat();
                seat.setShowId(showId);
                seat.setRowLabel(row);
                seat.setNumber(number);
                seat.setStatus(SeatStatus.AVAILABLE);
                seat.setVersion(0L);
                seats.add(seat);
            }
        }
        return seats;
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

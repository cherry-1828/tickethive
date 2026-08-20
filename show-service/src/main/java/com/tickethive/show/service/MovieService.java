package com.tickethive.show.service;

import com.tickethive.show.cache.CacheKeys;
import com.tickethive.show.cache.RedisCacheAside;
import com.tickethive.show.dto.MovieResponse;
import com.tickethive.show.dto.ShowResponse;
import com.tickethive.show.exception.NotFoundException;
import com.tickethive.show.repo.MovieRepository;
import com.tickethive.show.repo.ShowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final RedisCacheAside cache;

    public MovieService(MovieRepository movieRepository, ShowRepository showRepository, RedisCacheAside cache) {
        this.movieRepository = movieRepository;
        this.showRepository = showRepository;
        this.cache = cache;
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> listMovies() {
        return cache.getOrLoadList(CacheKeys.movies(), MovieResponse.class, () ->
                movieRepository.findAllByOrderByTitleAsc().stream()
                        .map(MovieResponse::from)
                        .toList());
    }

    @Transactional(readOnly = true)
    public List<ShowResponse> listShows(UUID movieId) {
        var movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new NotFoundException("Movie not found: " + movieId));
        return cache.getOrLoadList(CacheKeys.movieShows(movieId), ShowResponse.class, () ->
                showRepository.findByMovieIdOrderByStartAtAsc(movieId).stream()
                        .map(show -> ShowResponse.from(show, movie.getTitle()))
                        .toList());
    }
}

package com.tickethive.show.web;

import com.tickethive.show.dto.MovieResponse;
import com.tickethive.show.dto.ShowResponse;
import com.tickethive.show.service.MovieService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public List<MovieResponse> listMovies() {
        return movieService.listMovies();
    }

    @GetMapping("/{id}/shows")
    public List<ShowResponse> listShows(@PathVariable UUID id) {
        return movieService.listShows(id);
    }
}

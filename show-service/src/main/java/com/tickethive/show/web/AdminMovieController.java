package com.tickethive.show.web;

import com.tickethive.show.dto.CreateMovieRequest;
import com.tickethive.show.dto.CreateShowRequest;
import com.tickethive.show.dto.MovieResponse;
import com.tickethive.show.dto.ShowResponse;
import com.tickethive.show.dto.UpdateMovieRequest;
import com.tickethive.show.service.AdminCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/movies")
public class AdminMovieController {

    private final AdminCatalogService adminCatalogService;

    public AdminMovieController(AdminCatalogService adminCatalogService) {
        this.adminCatalogService = adminCatalogService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovieResponse create(@Valid @RequestBody CreateMovieRequest request) {
        return adminCatalogService.createMovie(request);
    }

    @PutMapping("/{id}")
    public MovieResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateMovieRequest request) {
        return adminCatalogService.updateMovie(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        adminCatalogService.deleteMovie(id);
    }

    @PostMapping("/{id}/shows")
    @ResponseStatus(HttpStatus.CREATED)
    public ShowResponse createShow(@PathVariable UUID id, @Valid @RequestBody CreateShowRequest request) {
        return adminCatalogService.createShow(id, request);
    }
}

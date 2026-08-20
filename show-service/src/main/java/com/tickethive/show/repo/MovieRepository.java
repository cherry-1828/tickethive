package com.tickethive.show.repo;

import com.tickethive.show.domain.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MovieRepository extends JpaRepository<Movie, UUID> {

    List<Movie> findAllByOrderByTitleAsc();

    boolean existsByTitleIgnoreCaseAndLanguageIgnoreCase(String title, String language);

    boolean existsByTitleIgnoreCaseAndLanguageIgnoreCaseAndIdNot(String title, String language, UUID id);
}

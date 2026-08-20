package com.tickethive.show.repo;

import com.tickethive.show.domain.Show;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ShowRepository extends JpaRepository<Show, UUID> {

    List<Show> findByMovieIdOrderByStartAtAsc(UUID movieId);
}

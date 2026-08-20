package com.tickethive.show.repo;

import com.tickethive.show.domain.Seat;
import com.tickethive.show.domain.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SeatRepository extends JpaRepository<Seat, UUID> {

    List<Seat> findByShowIdOrderByRowLabelAscNumberAsc(UUID showId);

    List<Seat> findByHoldId(UUID holdId);

    List<Seat> findByHoldIdAndStatus(UUID holdId, SeatStatus status);

    boolean existsByShowIdInAndStatus(List<UUID> showIds, SeatStatus status);
}

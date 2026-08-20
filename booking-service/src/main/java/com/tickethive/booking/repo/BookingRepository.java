package com.tickethive.booking.repo;

import com.tickethive.booking.domain.Booking;
import com.tickethive.booking.domain.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    List<Booking> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String userEmail);

    List<Booking> findByUserIdOrderByCreatedAtDesc(UUID userId);

    List<Booking> findAllByOrderByCreatedAtDesc();

    List<Booking> findByStatusAndHoldExpiresAtBefore(BookingStatus status, Instant cutoff);
}

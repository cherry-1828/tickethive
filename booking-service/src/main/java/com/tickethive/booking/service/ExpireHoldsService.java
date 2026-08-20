package com.tickethive.booking.service;

import com.tickethive.booking.cache.CacheKeys;
import com.tickethive.booking.cache.RedisCacheAside;
import com.tickethive.booking.client.ShowServiceClient;
import com.tickethive.booking.domain.Booking;
import com.tickethive.booking.domain.BookingStatus;
import com.tickethive.booking.repo.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ExpireHoldsService {

    private static final Logger log = LoggerFactory.getLogger(ExpireHoldsService.class);

    private final BookingRepository bookingRepository;
    private final ShowServiceClient showServiceClient;
    private final RedisCacheAside cache;

    public ExpireHoldsService(
            BookingRepository bookingRepository,
            ShowServiceClient showServiceClient,
            RedisCacheAside cache
    ) {
        this.bookingRepository = bookingRepository;
        this.showServiceClient = showServiceClient;
        this.cache = cache;
    }

    @Transactional
    public int expireDueHolds() {
        List<Booking> due = bookingRepository.findByStatusAndHoldExpiresAtBefore(BookingStatus.HOLD, Instant.now());
        int expired = 0;
        for (Booking booking : due) {
            try {
                showServiceClient.releaseHold(booking.getShowId(), booking.getId());
                booking.setStatus(BookingStatus.EXPIRED);
                bookingRepository.save(booking);
                if (booking.getUserId() != null) {
                    cache.evictAfterCommit(
                            CacheKeys.booking(booking.getId()),
                            CacheKeys.bookingsByUser(booking.getUserId()),
                            CacheKeys.allBookings()
                    );
                } else {
                    cache.evictAfterCommit(CacheKeys.booking(booking.getId()), CacheKeys.allBookings());
                }
                expired++;
                log.info("Scheduler expired booking {}", booking.getId());
            } catch (Exception ex) {
                log.warn("Failed to expire booking {}: {}", booking.getId(), ex.getMessage());
            }
        }
        return expired;
    }
}

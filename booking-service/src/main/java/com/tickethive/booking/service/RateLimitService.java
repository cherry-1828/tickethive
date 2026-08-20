package com.tickethive.booking.service;

import com.tickethive.booking.exception.TooManyRequestsException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class RateLimitService {

    private final StringRedisTemplate redis;
    private final int maxHoldsPerMinute;

    public RateLimitService(
            StringRedisTemplate redis,
            @Value("${tickethive.rate-limit.holds-per-minute:5}") int maxHoldsPerMinute
    ) {
        this.redis = redis;
        this.maxHoldsPerMinute = maxHoldsPerMinute;
    }

    public void checkHold(UUID userId) {
        String key = "tickethive:ratelimit:hold:" + userId;
        try {
            Long count = redis.opsForValue().increment(key);
            if (count != null && count == 1L) {
                redis.expire(key, Duration.ofMinutes(1));
            }
            if (count != null && count > maxHoldsPerMinute) {
                throw new TooManyRequestsException("Too many seat reservations. Try again in a minute.");
            }
        } catch (TooManyRequestsException ex) {
            throw ex;
        } catch (Exception ex) {
            // Redis down should not block booking
        }
    }
}

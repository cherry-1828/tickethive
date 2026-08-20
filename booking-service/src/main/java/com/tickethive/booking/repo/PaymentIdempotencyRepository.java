package com.tickethive.booking.repo;

import com.tickethive.booking.domain.PaymentIdempotency;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentIdempotencyRepository extends JpaRepository<PaymentIdempotency, String> {
}

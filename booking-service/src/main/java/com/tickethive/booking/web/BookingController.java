package com.tickethive.booking.web;

import com.tickethive.booking.dto.CreateBookingRequest;
import com.tickethive.booking.dto.TicketResponse;
import com.tickethive.booking.security.SecurityUtils;
import com.tickethive.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse create(@Valid @RequestBody CreateBookingRequest request) {
        return bookingService.createHold(SecurityUtils.currentUser(), request);
    }

    @PostMapping("/{id}/pay")
    public TicketResponse pay(
            @PathVariable UUID id,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        return bookingService.pay(SecurityUtils.currentUser(), id, idempotencyKey);
    }

    @GetMapping("/me")
    public List<TicketResponse> mine() {
        return bookingService.listMine(SecurityUtils.currentUser());
    }

    @GetMapping("/{id}")
    public TicketResponse get(@PathVariable UUID id) {
        return bookingService.getMine(SecurityUtils.currentUser(), id);
    }
}

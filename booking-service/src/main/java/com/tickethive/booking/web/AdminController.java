package com.tickethive.booking.web;

import com.tickethive.booking.dto.TicketResponse;
import com.tickethive.booking.dto.UserSummary;
import com.tickethive.booking.service.AuthService;
import com.tickethive.booking.service.BookingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final BookingService bookingService;
    private final AuthService authService;

    public AdminController(BookingService bookingService, AuthService authService) {
        this.bookingService = bookingService;
        this.authService = authService;
    }

    @GetMapping("/bookings")
    public List<TicketResponse> allBookings() {
        return bookingService.listAll();
    }

    @GetMapping("/users")
    public List<UserSummary> users() {
        return authService.listUsers();
    }
}

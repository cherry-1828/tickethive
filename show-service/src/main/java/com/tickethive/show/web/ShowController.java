package com.tickethive.show.web;

import com.tickethive.show.dto.HoldRequest;
import com.tickethive.show.dto.HoldResponse;
import com.tickethive.show.dto.SeatResponse;
import com.tickethive.show.dto.ShowResponse;
import com.tickethive.show.service.SeatHoldService;
import com.tickethive.show.service.ShowQueryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shows")
public class ShowController {

    private final ShowQueryService showQueryService;
    private final SeatHoldService seatHoldService;

    public ShowController(ShowQueryService showQueryService, SeatHoldService seatHoldService) {
        this.showQueryService = showQueryService;
        this.seatHoldService = seatHoldService;
    }

    @GetMapping("/{showId}")
    public ShowResponse getShow(@PathVariable UUID showId) {
        return showQueryService.getShow(showId);
    }

    @GetMapping("/{showId}/seats")
    public List<SeatResponse> listSeats(@PathVariable UUID showId) {
        return showQueryService.listSeats(showId);
    }

    @PostMapping("/{showId}/holds")
    @ResponseStatus(HttpStatus.CREATED)
    public HoldResponse holdSeats(@PathVariable UUID showId, @Valid @RequestBody HoldRequest request) {
        return seatHoldService.holdSeats(showId, request);
    }

    @PostMapping("/{showId}/holds/{holdId}/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmHold(@PathVariable UUID showId, @PathVariable UUID holdId) {
        seatHoldService.confirmHold(showId, holdId);
    }

    @PostMapping("/{showId}/holds/{holdId}/release")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void releaseHold(@PathVariable UUID showId, @PathVariable UUID holdId) {
        seatHoldService.releaseHold(showId, holdId);
    }
}

package com.tickethive.booking.client;

import com.tickethive.booking.dto.HoldSeatsRequest;
import com.tickethive.booking.dto.SeatView;
import com.tickethive.booking.dto.ShowDetails;
import com.tickethive.booking.exception.ConflictException;
import com.tickethive.booking.exception.NotFoundException;
import com.tickethive.booking.exception.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class ShowServiceClient {

    private static final Logger log = LoggerFactory.getLogger(ShowServiceClient.class);
    private static final ParameterizedTypeReference<List<SeatView>> SEATS = new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    public ShowServiceClient(RestClient showServiceRestClient) {
        this.restClient = showServiceRestClient;
    }

    @CircuitBreaker(name = "showService", fallbackMethod = "getShowFallback")
    public ShowDetails getShow(UUID showId) {
        try {
            return restClient.get()
                    .uri("/api/v1/shows/{showId}", showId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        if (response.getStatusCode().value() == 404) {
                            throw new NotFoundException("Show not found: " + showId);
                        }
                    })
                    .body(ShowDetails.class);
        } catch (NotFoundException ex) {
            throw ex;
        } catch (ResourceAccessException ex) {
            throw new ServiceUnavailableException("Show service is unavailable");
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new NotFoundException("Show not found: " + showId);
            }
            log.warn("Show service getShow failed: {}", ex.getMessage());
            throw new ServiceUnavailableException("Show service error");
        }
    }

    @CircuitBreaker(name = "showService", fallbackMethod = "listSeatsFallback")
    public List<SeatView> listSeats(UUID showId) {
        try {
            return restClient.get()
                    .uri("/api/v1/shows/{showId}/seats", showId)
                    .retrieve()
                    .body(SEATS);
        } catch (ResourceAccessException ex) {
            throw new ServiceUnavailableException("Show service is unavailable");
        } catch (RestClientResponseException ex) {
            log.warn("Show service listSeats failed: {}", ex.getMessage());
            throw new ServiceUnavailableException("Show service error");
        }
    }

    @CircuitBreaker(name = "showService", fallbackMethod = "holdSeatsFallback")
    public void holdSeats(UUID showId, UUID bookingId, List<UUID> seatIds, Instant expiresAt) {
        try {
            restClient.post()
                    .uri("/api/v1/shows/{showId}/holds", showId)
                    .body(new HoldSeatsRequest(bookingId, seatIds, expiresAt))
                    .retrieve()
                    .onStatus(status -> status.value() == 409, (request, response) -> {
                        throw new ConflictException("Seat already taken");
                    })
                    .toBodilessEntity();
        } catch (ConflictException ex) {
            throw ex;
        } catch (ResourceAccessException ex) {
            throw new ServiceUnavailableException("Show service is unavailable");
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 409) {
                throw new ConflictException("Seat already taken");
            }
            log.warn("Show service hold failed: {}", ex.getMessage());
            throw new ServiceUnavailableException("Show service error while holding seats");
        }
    }

    @CircuitBreaker(name = "showService", fallbackMethod = "confirmHoldFallback")
    public void confirmHold(UUID showId, UUID holdId) {
        try {
            restClient.post()
                    .uri("/api/v1/shows/{showId}/holds/{holdId}/confirm", showId, holdId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (ResourceAccessException ex) {
            throw new ServiceUnavailableException("Show service is unavailable");
        } catch (RestClientResponseException ex) {
            log.warn("Show service confirm failed: {}", ex.getMessage());
            throw new ServiceUnavailableException("Show service error while confirming seats");
        }
    }

    @CircuitBreaker(name = "showService", fallbackMethod = "releaseHoldFallback")
    public void releaseHold(UUID showId, UUID holdId) {
        try {
            restClient.post()
                    .uri("/api/v1/shows/{showId}/holds/{holdId}/release", showId, holdId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (ResourceAccessException ex) {
            throw new ServiceUnavailableException("Show service is unavailable");
        } catch (RestClientResponseException ex) {
            log.warn("Show service release failed: {}", ex.getMessage());
            throw new ServiceUnavailableException("Show service error while releasing seats");
        }
    }

    private ShowDetails getShowFallback(UUID showId, Throwable ex) {
        rethrowKnown(ex);
        throw new ServiceUnavailableException("Seats temporarily unavailable. Please try again.");
    }

    private List<SeatView> listSeatsFallback(UUID showId, Throwable ex) {
        rethrowKnown(ex);
        throw new ServiceUnavailableException("Seats temporarily unavailable. Please try again.");
    }

    private void holdSeatsFallback(UUID showId, UUID bookingId, List<UUID> seatIds, Instant expiresAt, Throwable ex) {
        rethrowKnown(ex);
        throw new ServiceUnavailableException("Seats temporarily unavailable. Please try again.");
    }

    private void confirmHoldFallback(UUID showId, UUID holdId, Throwable ex) {
        rethrowKnown(ex);
        throw new ServiceUnavailableException("Seats temporarily unavailable. Please try again.");
    }

    private void releaseHoldFallback(UUID showId, UUID holdId, Throwable ex) {
        rethrowKnown(ex);
        throw new ServiceUnavailableException("Seats temporarily unavailable. Please try again.");
    }

    private void rethrowKnown(Throwable ex) {
        if (ex instanceof NotFoundException notFound) {
            throw notFound;
        }
        if (ex instanceof ConflictException conflict) {
            throw conflict;
        }
        if (ex instanceof ServiceUnavailableException unavailable) {
            throw unavailable;
        }
    }
}

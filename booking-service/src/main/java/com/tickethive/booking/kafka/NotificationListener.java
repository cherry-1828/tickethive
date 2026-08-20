package com.tickethive.booking.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    private final ObjectMapper objectMapper;

    public NotificationListener(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${tickethive.kafka.topic}", groupId = "tickethive-notification")
    public void onBookingConfirmed(String payload) {
        try {
            BookingConfirmedEvent event = objectMapper.readValue(payload, BookingConfirmedEvent.class);
            log.info("email sent to {} for booking {}", event.userEmail(), event.bookingId());
        } catch (Exception ex) {
            log.warn("Failed to handle booking confirmed notification: {}", ex.getMessage());
        }
    }
}

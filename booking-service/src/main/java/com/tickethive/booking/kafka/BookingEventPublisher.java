package com.tickethive.booking.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tickethive.booking.domain.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Component
public class BookingEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(BookingEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public BookingEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${tickethive.kafka.topic}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    public void publishConfirmed(Booking booking) {
        BookingConfirmedEvent event = new BookingConfirmedEvent(
                booking.getId(),
                booking.getUserEmail(),
                booking.getShowId(),
                booking.seatIds(),
                booking.getAmount(),
                Instant.now()
        );
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, booking.getId().toString(), payload).get(2, TimeUnit.SECONDS);
            log.info("Published {} for booking {}", topic, booking.getId());
        } catch (JsonProcessingException ex) {
            log.warn("Could not serialize booking confirmed event for {}: {}", booking.getId(), ex.getMessage());
        } catch (Exception ex) {
            log.warn("Could not publish booking confirmed notification for {}: {}", booking.getId(), ex.getMessage());
        }
    }
}

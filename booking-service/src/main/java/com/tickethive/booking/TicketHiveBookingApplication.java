package com.tickethive.booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TicketHiveBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketHiveBookingApplication.class, args);
    }
}

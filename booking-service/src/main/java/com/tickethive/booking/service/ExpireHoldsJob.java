package com.tickethive.booking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpireHoldsJob {

    private static final Logger log = LoggerFactory.getLogger(ExpireHoldsJob.class);

    private final ExpireHoldsService expireHoldsService;

    public ExpireHoldsJob(ExpireHoldsService expireHoldsService) {
        this.expireHoldsService = expireHoldsService;
    }

    @Scheduled(fixedDelayString = "${tickethive.expire.interval-ms:30000}")
    public void run() {
        int expired = expireHoldsService.expireDueHolds();
        if (expired > 0) {
            log.info("ExpireHoldsJob released {} expired hold(s)", expired);
        }
    }
}

package com.tickethive.show.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateShowRequest(
        @NotBlank @Size(max = 100) String screenName,
        @NotNull Instant startAt,
        @NotNull @DecimalMin("1.00") BigDecimal price
) {
}

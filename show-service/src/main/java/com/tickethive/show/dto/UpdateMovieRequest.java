package com.tickethive.show.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateMovieRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 50) String language,
        @NotNull @Min(1) Integer durationMinutes,
        @Size(max = 500) String posterUrl
) {
}

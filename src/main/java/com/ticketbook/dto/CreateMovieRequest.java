package com.ticketbook.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateMovieRequest(
        @NotBlank String title,
        String language,
        @Min(1) int durationMinutes
) {
}

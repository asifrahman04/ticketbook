package com.ticketbook.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateShowRequest(
        @NotNull Long movieId,
        @NotBlank String screen,
        @NotNull LocalDateTime startTime,
        @Min(1) @Max(26) int rows,
        @Min(1) @Max(50) int seatsPerRow
) {
}

package com.ticketbook.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateBookingRequest(
        @NotNull Long showId,
        @NotEmpty @Size(max = 10) List<Long> seatIds,
        @NotBlank String userName
) {
}

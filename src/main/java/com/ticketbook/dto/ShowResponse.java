package com.ticketbook.dto;

import com.ticketbook.entity.Show;

import java.time.LocalDateTime;

public record ShowResponse(Long id, Long movieId, String movieTitle, String screen, LocalDateTime startTime) {

    public static ShowResponse from(Show show) {
        return new ShowResponse(
                show.getId(),
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                show.getScreen(),
                show.getStartTime()
        );
    }
}

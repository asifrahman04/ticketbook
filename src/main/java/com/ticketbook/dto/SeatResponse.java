package com.ticketbook.dto;

import com.ticketbook.entity.Seat;
import com.ticketbook.entity.SeatStatus;

public record SeatResponse(Long id, String seatLabel, SeatStatus status) {

    public static SeatResponse from(Seat seat) {
        return new SeatResponse(seat.getId(), seat.getSeatLabel(), seat.getStatus());
    }
}

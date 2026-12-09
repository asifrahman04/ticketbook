package com.ticketbook.dto;

import com.ticketbook.entity.Booking;
import com.ticketbook.entity.Seat;

import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(Long id, Long showId, String userName, List<String> seats, LocalDateTime createdAt) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getShow().getId(),
                booking.getUserName(),
                booking.getSeats().stream().map(Seat::getSeatLabel).sorted().toList(),
                booking.getCreatedAt()
        );
    }
}

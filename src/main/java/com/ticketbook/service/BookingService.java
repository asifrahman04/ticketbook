package com.ticketbook.service;

import com.ticketbook.dto.BookingResponse;
import com.ticketbook.dto.CreateBookingRequest;
import com.ticketbook.entity.Booking;
import com.ticketbook.entity.Seat;
import com.ticketbook.entity.SeatStatus;
import com.ticketbook.entity.Show;
import com.ticketbook.exception.ResourceNotFoundException;
import com.ticketbook.exception.SeatUnavailableException;
import com.ticketbook.repository.BookingRepository;
import com.ticketbook.repository.SeatRepository;
import com.ticketbook.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;

    // Everything below happens in ONE transaction. The row locks taken in step 1 are held
    // until this method finishes (commit), so no other booking can sneak in between our
    // "is it available?" check and our "mark it booked" update.
    @Transactional
    public BookingResponse book(CreateBookingRequest request) {
        Show show = showRepository.findById(request.showId())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found: " + request.showId()));

        List<Long> seatIds = request.seatIds().stream().distinct().toList();

        // 1. Lock the requested seat rows (SELECT ... FOR UPDATE).
        List<Seat> seats = seatRepository.findByIdInForUpdate(seatIds);
        if (seats.size() != seatIds.size()) {
            throw new ResourceNotFoundException("One or more seats do not exist");
        }

        // 2. Every seat must belong to this show and still be AVAILABLE.
        for (Seat seat : seats) {
            if (!seat.getShow().getId().equals(show.getId())) {
                throw new ResourceNotFoundException(
                        "Seat " + seat.getId() + " does not belong to show " + show.getId());
            }
            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new SeatUnavailableException("Seat " + seat.getSeatLabel() + " is already booked");
            }
        }

        // 3. Mark booked and save the booking. If anything above threw, nothing is saved.
        seats.forEach(seat -> seat.setStatus(SeatStatus.BOOKED));

        Booking booking = new Booking();
        booking.setShow(show);
        booking.setUserName(request.userName());
        booking.setCreatedAt(LocalDateTime.now());
        booking.setSeats(seats);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public BookingResponse get(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .map(BookingResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));
    }
}

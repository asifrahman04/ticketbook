package com.ticketbook.service;

import com.ticketbook.dto.CreateShowRequest;
import com.ticketbook.entity.Movie;
import com.ticketbook.entity.Seat;
import com.ticketbook.entity.Show;
import com.ticketbook.exception.ResourceNotFoundException;
import com.ticketbook.repository.MovieRepository;
import com.ticketbook.repository.SeatRepository;
import com.ticketbook.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowService {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;

    // @Transactional: the show and all its seats are saved together.
    // If seat creation fails halfway, the show is rolled back too.
    @Transactional
    public Show createShow(CreateShowRequest request) {
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found: " + request.movieId()));

        Show show = new Show();
        show.setMovie(movie);
        show.setScreen(request.screen());
        show.setStartTime(request.startTime());
        show = showRepository.save(show);

        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < request.rows(); r++) {
            char rowLetter = (char) ('A' + r);
            for (int n = 1; n <= request.seatsPerRow(); n++) {
                Seat seat = new Seat();
                seat.setShow(show);
                seat.setSeatLabel("" + rowLetter + n);
                seats.add(seat);
            }
        }
        seatRepository.saveAll(seats);
        return show;
    }

    @Transactional(readOnly = true)
    public List<Seat> getSeats(Long showId) {
        if (!showRepository.existsById(showId)) {
            throw new ResourceNotFoundException("Show not found: " + showId);
        }
        return seatRepository.findByShowIdOrderBySeatLabel(showId);
    }
}

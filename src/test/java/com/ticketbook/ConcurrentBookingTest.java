package com.ticketbook;

import com.ticketbook.dto.CreateBookingRequest;
import com.ticketbook.dto.CreateShowRequest;
import com.ticketbook.entity.Movie;
import com.ticketbook.entity.Seat;
import com.ticketbook.entity.Show;
import com.ticketbook.exception.SeatUnavailableException;
import com.ticketbook.repository.MovieRepository;
import com.ticketbook.service.BookingService;
import com.ticketbook.service.ShowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

// The whole point of the project: 20 users try to book the SAME seat at the SAME time.
// Exactly one must win, the other 19 must get SeatUnavailableException.
@SpringBootTest
class ConcurrentBookingTest {

    @Autowired MovieRepository movieRepository;
    @Autowired ShowService showService;
    @Autowired BookingService bookingService;

    @Test
    void onlyOneUserCanBookTheSameSeat() throws Exception {
        Movie movie = new Movie();
        movie.setTitle("Test Movie");
        movie.setDurationMinutes(120);
        movie = movieRepository.save(movie);

        Show show = showService.createShow(
                new CreateShowRequest(movie.getId(), "Screen 1", LocalDateTime.now().plusDays(1), 1, 5));
        Seat seat = showService.getSeats(show.getId()).get(0);

        int users = 20;
        ExecutorService pool = Executors.newFixedThreadPool(users);
        CountDownLatch startTogether = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        List<Future<?>> futures = new java.util.ArrayList<>();
        for (int i = 0; i < users; i++) {
            String user = "user" + i;
            futures.add(pool.submit(() -> {
                startTogether.await();
                try {
                    bookingService.book(new CreateBookingRequest(show.getId(), List.of(seat.getId()), user));
                    success.incrementAndGet();
                } catch (SeatUnavailableException e) {
                    rejected.incrementAndGet();
                }
                return null;
            }));
        }

        startTogether.countDown();
        for (Future<?> f : futures) {
            f.get(30, TimeUnit.SECONDS);
        }
        pool.shutdown();

        assertEquals(1, success.get(), "exactly one booking must succeed");
        assertEquals(users - 1, rejected.get(), "everyone else must be rejected");
    }
}

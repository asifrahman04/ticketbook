package com.ticketbook.controller;

import com.ticketbook.dto.CreateMovieRequest;
import com.ticketbook.entity.Movie;
import com.ticketbook.repository.MovieRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieRepository movieRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Movie create(@Valid @RequestBody CreateMovieRequest request) {
        Movie movie = new Movie();
        movie.setTitle(request.title());
        movie.setLanguage(request.language());
        movie.setDurationMinutes(request.durationMinutes());
        return movieRepository.save(movie);
    }

    @GetMapping
    public List<Movie> list() {
        return movieRepository.findAll();
    }
}

package com.ticketbook.controller;

import com.ticketbook.dto.CreateShowRequest;
import com.ticketbook.dto.SeatResponse;
import com.ticketbook.dto.ShowResponse;
import com.ticketbook.service.ShowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
public class ShowController {

    private final ShowService showService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShowResponse create(@Valid @RequestBody CreateShowRequest request) {
        return ShowResponse.from(showService.createShow(request));
    }

    @GetMapping("/{showId}/seats")
    public List<SeatResponse> seats(@PathVariable Long showId) {
        return showService.getSeats(showId).stream().map(SeatResponse::from).toList();
    }
}

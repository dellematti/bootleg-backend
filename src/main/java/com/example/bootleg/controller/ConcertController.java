package com.example.bootleg.controller;


import com.example.bootleg.dto.EventDto;
import com.example.bootleg.service.ConcertService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/concerts")
@CrossOrigin(origins = "http://localhost:4200") // Il tuo porto Angular
public class ConcertController {

    private final ConcertService concertService;

    public ConcertController(ConcertService concertService) {
        this.concertService = concertService;
    }


    @GetMapping("/italy")
    public List<EventDto> getEvents() {
        return concertService.getUpcomingItalianConcerts();
    }

}
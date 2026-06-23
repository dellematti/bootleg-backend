package com.example.bootleg.controller;

import com.example.bootleg.dto.ConcertSetlistDto;
import com.example.bootleg.dto.EventDto;
import com.example.bootleg.model.Concert;
import com.example.bootleg.service.ConcertService;
import com.example.bootleg.service.SetlistService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/concerts")
@CrossOrigin(origins = "http://localhost:4200") // Sostituisci con la porta del tuo frontend se diversa
public class ConcertController {

    private final ConcertService concertService;
    private final SetlistService setlistService;

    // Spring inietterà automaticamente entrambi i servizi nel costruttore
    public ConcertController(ConcertService concertService, SetlistService setlistService) {
        this.concertService = concertService;
        this.setlistService = setlistService;
    }

    // 1. Endpoint per la Homepage (Ticketmaster)
    @GetMapping("/italy")
    public List<EventDto> getEvents() {
        return concertService.getUpcomingItalianConcerts();
    }

    // 2. Endpoint per i dettagli anagrafici del singolo concerto (Risolve l'errore precedente)
    @GetMapping("/{id}")
    public Concert getById(@PathVariable Long id) {
        return concertService.getConcertById(id);
    }

    // 3. Endpoint per la scaletta del concerto (Setlist.fm)
    @GetMapping("/{concertId}/setlist")
    public ConcertSetlistDto getSetlist(@PathVariable Long concertId) {
        return setlistService.getSetlistForConcert(concertId);
    }
}
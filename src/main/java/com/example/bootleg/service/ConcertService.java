package com.example.bootleg.service;

import com.example.bootleg.dto.EventDto;
import com.example.bootleg.exception.NotFoundException;
import com.example.bootleg.model.Concert;
import com.example.bootleg.repository.ConcertRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class ConcertService {

    private final RestClient restClient;
    private final ConcertRepository concertRepository; // 🌟 Iniezione del repository locale

    @Value("${ticketmaster.api.key}")
    private String apiKey;

    // Aggiornato il costruttore: Spring inietterà automaticamente il repository
    public ConcertService(ConcertRepository concertRepository) {
        this.concertRepository = concertRepository;
        this.restClient = RestClient.builder()
                .baseUrl("https://app.ticketmaster.com/discovery/v2")
                .build();
    }

    /**
     * 🏠 METODO PER LA HOMEPAGE (Invariato)
     * Continua a chiamare l'API esterna di Ticketmaster esattamente come prima.
     */
    public List<EventDto> getUpcomingItalianConcerts() {
        try {
            JsonNode root = this.restClient.get()
                    .uri("/events.json?classificationName=music&countryCode=IT&sort=date,asc&size=10&apikey={apiKey}", apiKey)
                    .retrieve()
                    .body(JsonNode.class);

            List<EventDto> events = new ArrayList<>();

            if (root != null && root.has("_embedded") && root.get("_embedded").has("events")) {
                JsonNode jsonEvents = root.get("_embedded").get("events");

                for (JsonNode node : jsonEvents) {
                    String id = node.path("id").asText();
                    String name = node.path("name").asText();
                    String date = node.path("dates").path("start").path("localDate").asText();
                    String ticketUrl = node.path("url").asText();
                    String imageUrl = node.path("images").path(0).path("url").asText();

                    JsonNode venueNode = node.path("_embedded").path("venues").path(0);
                    String venue = venueNode.path("name").asText();
                    String city = venueNode.path("city").path("name").asText();

                    events.add(new EventDto(id, name, date, city, venue, imageUrl, ticketUrl));
                }
            }
            return events;

        } catch (Exception e) {
            System.out.println("[ERRORE TICKETMASTER]: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * 🔍 METODO PER IL DETTAGLIO CONCERTO (Nuovo)
     * Recupera i dati anagrafici del concerto cliccato dall'utente usando il DB locale.
     */
    public Concert getConcertById(Long id) {
        return concertRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Concerto con ID " + id + " non trovato nel database locale"));
    }
}
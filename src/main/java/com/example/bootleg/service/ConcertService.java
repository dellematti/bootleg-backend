package com.example.bootleg.service;

import com.example.bootleg.dto.EventDto;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;


@Service
public class ConcertService {

    private final RestClient restClient;

    @Value("${ticketmaster.api.key}")
    private String apiKey;

    public ConcertService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://app.ticketmaster.com/discovery/v2")
                .build();
    }

    public List<EventDto> getUpcomingItalianConcerts() {
        try {
            JsonNode root = this.restClient.get()
                    .uri("/events.json?classificationName=music&countryCode=IT&sort=date,asc&size=10&apikey={apiKey}", apiKey)
                    .retrieve()
                    .body(JsonNode.class);

            List<EventDto> events = new ArrayList<>();

            // Ticketmaster racchiude gli eventi dentro _embedded.events
            if (root != null && root.has("_embedded") && root.get("_embedded").has("events")) {
                JsonNode jsonEvents = root.get("_embedded").get("events");

                for (JsonNode node : jsonEvents) {
                    String id = node.path("id").asText();
                    String name = node.path("name").asText();
                    String date = node.path("dates").path("start").path("localDate").asText();
                    String ticketUrl = node.path("url").asText();

                    // Prendiamo la prima immagine disponibile
                    String imageUrl = node.path("images").path(0).path("url").asText();

                    // Estraiamo città e location (venue)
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
}

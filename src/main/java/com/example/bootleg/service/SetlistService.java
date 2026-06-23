package com.example.bootleg.service;

import com.example.bootleg.dto.ConcertSetlistDto;
import com.example.bootleg.exception.NotFoundException;
import com.example.bootleg.model.Concert;
import com.example.bootleg.repository.ConcertRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SetlistService {

    private final ConcertRepository concertRepository;
    private final RestClient setlistRestClient;
    private final String apiKey;

    public SetlistService(ConcertRepository concertRepository,
                          RestClient.Builder restClientBuilder,
                          @Value("${setlist.api.key}") String apiKey) {
        this.concertRepository = concertRepository;
        this.apiKey = apiKey;
        this.setlistRestClient = restClientBuilder
                .baseUrl("https://api.setlist.fm/rest/1.0")
                .defaultHeader("Accept", "application/json")
                .build();
    }

    public ConcertSetlistDto getSetlistForConcert(Long concertId) {
        Concert concert = concertRepository.findById(concertId)
                .orElseThrow(() -> new NotFoundException("Concerto non trovato"));

        String setlistId = concert.getSetlistId();
        if (setlistId == null || setlistId.isBlank()) {
            throw new NotFoundException("Setlist non disponibile per questo concerto");
        }

        JsonNode root;
        try {
            root = setlistRestClient.get()
                    .uri("/setlist/{id}", setlistId)
                    .header("x-api-key", apiKey)
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientException ex) {
            throw new NotFoundException("Impossibile recuperare i dati da Setlist.fm in questo momento");
        }

        return toDto(concert, root);
    }

    private ConcertSetlistDto toDto(Concert concert, JsonNode root) {
        LocalDate eventDate = parseDate(root.path("eventDate"));
        String venue = extractText(root.path("venue"), "name");
        String city = extractCity(root.path("venue").path("city"));
        String artistName = extractText(root.path("artist"), "name");
        if (artistName.isBlank()) {
            artistName = concert.getArtist() != null ? concert.getArtist().getName() : "";
        }

        List<ConcertSetlistDto.SetDto> sets = parseSets(root);

        return new ConcertSetlistDto(
                concert.getId(),
                concert.getSetlistId(),
                concert.getName(),
                artistName,
                eventDate,
                venue,
                city,
                sets
        );
    }

    private LocalDate parseDate(JsonNode dateNode) {
        if (dateNode == null || dateNode.isMissingNode() || dateNode.asText().isBlank()) {
            return null;
        }
        String dateValue = dateNode.asText();
        try {
            return LocalDate.parse(dateValue, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        } catch (Exception ex) {
            return LocalDate.parse(dateValue);
        }
    }

    private String extractCity(JsonNode cityNode) {
        if (cityNode == null || cityNode.isMissingNode()) {
            return "";
        }
        String name = extractText(cityNode, "name");
        String country = extractText(cityNode.path("country"), "name", "code");
        if (name.isBlank()) {
            return country;
        }
        return country.isBlank() ? name : name + " (" + country + ")";
    }

    private List<ConcertSetlistDto.SetDto> parseSets(JsonNode root) {
        JsonNode setsNode = root.path("sets");
        if (setsNode.isMissingNode()) {
            return List.of();
        }

        JsonNode setNodes = setsNode.path("set");
        List<JsonNode> sets = toNodeList(setNodes);
        if (sets.isEmpty()) {
            return List.of();
        }

        return sets.stream()
                .map(this::toSetDto)
                .collect(Collectors.toList());
    }

    private ConcertSetlistDto.SetDto toSetDto(JsonNode setNode) {
        String name = extractText(setNode, "name", "@name");
        if (name.isBlank()) {
            name = "Set";
        }
        List<ConcertSetlistDto.SongDto> songs = extractSongs(setNode.path("song"));
        return new ConcertSetlistDto.SetDto(name, songs);
    }

    private List<ConcertSetlistDto.SongDto> extractSongs(JsonNode songsNode) {
        List<JsonNode> nodes = toNodeList(songsNode);
        return nodes.stream()
                .map(node -> new ConcertSetlistDto.SongDto(extractText(node, "name", "@name")))
                .collect(Collectors.toList());
    }

    private List<JsonNode> toNodeList(JsonNode node) {
        if (node.isArray()) {
            List<JsonNode> results = new ArrayList<>();
            node.forEach(results::add);
            return results;
        }
        if (node.isObject()) {
            return List.of(node);
        }
        return List.of();
    }

    private String extractText(JsonNode node, String... keys) {
        if (node == null || node.isMissingNode()) {
            return "";
        }
        for (String key : keys) {
            JsonNode value = node.path(key);
            if (!value.isMissingNode() && !value.asText().isBlank()) {
                return value.asText();
            }
        }
        return "";
    }
}
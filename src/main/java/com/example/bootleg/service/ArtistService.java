package com.example.bootleg.service;

import com.example.bootleg.dto.*;
import com.example.bootleg.model.Artist;
import com.example.bootleg.model.Concert;
import com.example.bootleg.repository.ArtistRepository;
import com.example.bootleg.repository.ConcertRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import com.example.bootleg.exception.NotFoundException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ArtistService {

    @Value("${setlist.api.key}")
    private String apiKey;

    private final ArtistRepository artistRepository;
    private final ConcertRepository concertRepository;
    private final RestClient restClient;
    private final RestClient setlistRestClient;

    public ArtistService(ArtistRepository artistRepository,
                         RestClient.Builder restClientBuilder,
                         ConcertRepository concertRepository) {
        this.artistRepository = artistRepository;
        this.concertRepository = concertRepository;

        this.restClient = restClientBuilder
                .baseUrl("https://api.deezer.com")
                .build();

        this.setlistRestClient = RestClient.builder()
                .baseUrl("https://api.setlist.fm/rest/1.0")
                .defaultHeader("Accept", "application/json")
                .build();
    }

    public List<ArtistDto> searchArtists(String query) {
        DeezerSearchResponse response = this.restClient.get()
                .uri("/search/artist?q={query}", query)
                .retrieve()
                .body(DeezerSearchResponse.class);

        if (response == null || response.data() == null) {
            return List.of();
        }

        return response.data();
    }

    @Transactional(readOnly = true)
    public List<Artist> getAllArtists() {
        return artistRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Artist getArtistById(Long id) {
        return artistRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Artista non trovato"));
    }

    @Transactional
    public Artist createArtist(ArtistCreateRequestDto dto) {
        Artist artist = new Artist();
        artist.setName(dto.getName());
        return artistRepository.save(artist);
    }

    @Transactional
    public Artist updateArtist(Long id, ArtistCreateRequestDto dto) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Artista non trovato"));

        artist.setName(dto.getName());
        return artistRepository.save(artist);
    }

    @Transactional
    public void deleteArtist(Long id) {
        if (!artistRepository.existsById(id)) {
            throw new NotFoundException("Artista non trovato");
        }
        artistRepository.deleteById(id);
    }

    @Transactional
    public ArtistPageResponseDto getArtistPageData(Long artistId, int page, String cityFilter) {
        Artist artist = artistRepository.findById(artistId)
                .orElseGet(() -> {
                    ArtistDto deezerArtist = this.restClient.get()
                            .uri("/artist/{id}", artistId)
                            .retrieve()
                            .body(ArtistDto.class);

                    if (deezerArtist == null) {
                        throw new NotFoundException("Artista non trovato su Deezer");
                    }

                    Artist newArtist = new Artist();
                    newArtist.setId(artistId);
                    newArtist.setName(deezerArtist.name());
                    newArtist.setImageUrl(deezerArtist.imageUrl());
                    return artistRepository.save(newArtist);
                });

        List<Concert> existingLocalConcerts = concertRepository.findByArtistIdOrderByDateDesc(artistId);
        Set<String> existingSetlistIds = existingLocalConcerts.stream()
                .map(Concert::getSetlistId)
                .filter(Objects::nonNull)
                .map(String::trim)
                .collect(Collectors.toSet());
        Set<String> existingDateVenueKeys = existingLocalConcerts.stream()
                .map(c -> c.getDate() + "::" + c.getVenue().trim().toLowerCase())
                .collect(Collectors.toSet());

        // FIX ANCORAGGIO URL: Sfruttiamo uriBuilder per l'auto-encoding sicuro dei parametri
        try {
            SetlistResponseDto response = this.setlistRestClient.get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder.path("/search/setlists")
                                .queryParam("artistName", artist.getName())
                                .queryParam("p", page);
                        if (cityFilter != null && !cityFilter.isBlank()) {
                            builder.queryParam("cityName", cityFilter.trim());
                        }
                        return builder.build();
                    })
                    .header("x-api-key", this.apiKey)
                    .retrieve()
                    .body(SetlistResponseDto.class);

            if (response != null && response.setlist() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

                for (SetlistResponseDto.SetlistDto setlistDto : response.setlist()) {
                    LocalDate eventDate = LocalDate.parse(setlistDto.eventDate(), formatter);
                    String venueName = setlistDto.venue().name();
                    String normalizedVenue = venueName == null ? "" : venueName.trim().toLowerCase();
                    String setlistId = setlistDto.id();
                    String normalizedSetlistId = setlistId == null ? null : setlistId.trim();
                    String dateVenueKey = eventDate + "::" + normalizedVenue;

                    boolean exists = false;
                    if (normalizedSetlistId != null && !normalizedSetlistId.isBlank()) {
                        exists = existingSetlistIds.contains(normalizedSetlistId);
                    }
                    if (!exists) {
                        exists = existingDateVenueKeys.contains(dateVenueKey);
                    }

                    if (!exists) {
                        Concert newConcert = new Concert();
                        newConcert.setSetlistId(normalizedSetlistId);
                        newConcert.setDate(eventDate);
                        newConcert.setVenue(venueName);
                        newConcert.setCity(setlistDto.venue().city().name() + " (" + setlistDto.venue().city().country().code() + ")");
                        newConcert.setName(venueName);
                        newConcert.setArtist(artist);

                        concertRepository.save(newConcert);
                        if (normalizedSetlistId != null && !normalizedSetlistId.isBlank()) {
                            existingSetlistIds.add(normalizedSetlistId);
                        }
                        existingDateVenueKeys.add(dateVenueKey);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Nota: Setlist.fm non ha restituito dati. Uso fallback locale: " + e.getMessage());

            if (page == 1 && (cityFilter == null || cityFilter.isBlank()) && existingLocalConcerts.isEmpty()) {
                generateFallbackConcerts(artist);
            }
        }

        Pageable pageable = PageRequest.of(page - 1, 20, Sort.by("date").descending());
        Page<Concert> dbPage;

        if (cityFilter != null && !cityFilter.isBlank()) {
            dbPage = concertRepository.findByArtistIdAndCityContainingIgnoreCase(artistId, cityFilter.trim(), pageable);
        } else {
            dbPage = concertRepository.findByArtistId(artistId, pageable);
        }

        List<Concert> finalConcerts = dbPage.getContent().stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                c -> {
                                    if (c.getSetlistId() != null && !c.getSetlistId().isBlank()) {
                                        return c.getSetlistId().trim();
                                    }
                                    return c.getDate() + "::" + c.getVenue().trim().toLowerCase();
                                },
                                c -> c,
                                (first, second) -> first,
                                LinkedHashMap::new
                        ),
                        m -> new ArrayList<>(m.values())
                ));

        List<ArtistPageResponseDto.ConcertDto> concertDtos = finalConcerts.stream()
                .map(c -> new ArtistPageResponseDto.ConcertDto(
                        c.getId(),
                        c.getName(),
                        c.getDate(),
                        c.getVenue(),
                        c.getCity(),
                        c.getSetlistId(),
                        c.getTicketUrl(),
                        c.getImageUrl()
                ))
                .toList();

        return new ArtistPageResponseDto(artist.getId(), artist.getName(), artist.getImageUrl(), concertDtos);
    }

    private List<Concert> generateFallbackConcerts(Artist artist) {
        List<Concert> fallbacks = new ArrayList<>();

        Concert c1 = new Concert();
        c1.setName("Alcatraz");
        c1.setDate(LocalDate.of(2024, 5, 12));
        c1.setVenue("Alcatraz");
        c1.setCity("Milano (IT)");
        c1.setArtist(artist);
        fallbacks.add(concertRepository.save(c1));

        Concert c2 = new Concert();
        c2.setName("Piazza Castello");
        c2.setDate(LocalDate.of(2023, 7, 19));
        c2.setVenue("Piazza Castello");
        c2.setCity("Torino (IT)");
        c2.setArtist(artist);
        fallbacks.add(concertRepository.save(c2));

        return fallbacks;
    }
}
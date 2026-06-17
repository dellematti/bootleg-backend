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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ArtistService {

    @Value("${setlist.api.key}")
    private String apiKey; // 🎫 Presa dalle variabili d'ambiente

    private final ArtistRepository artistRepository;
    private final ConcertRepository concertRepository;
    private final RestClient restClient;        // Client per Deezer
    private final RestClient setlistRestClient; // Client per Setlist.fm

    public ArtistService(ArtistRepository artistRepository,
                         RestClient.Builder restClientBuilder,
                         ConcertRepository concertRepository) {
        this.artistRepository = artistRepository;
        this.concertRepository = concertRepository;

        // Inizializzazione Client Deezer
        this.restClient = restClientBuilder
                .baseUrl("https://api.deezer.com")
                .build();

        // Inizializzazione Client Setlist.fm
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artista non trovato"));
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artista non trovato"));

        artist.setName(dto.getName());
        return artistRepository.save(artist);
    }

    @Transactional
    public void deleteArtist(Long id) {
        if (!artistRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Artista non trovato");
        }
        artistRepository.deleteById(id);
    }

    @Transactional
    public ArtistPageResponseDto getArtistPageData(Long artistId, int page, String cityFilter) {
        // 1. Trova o crea l'artista da Deezer
        Artist artist = artistRepository.findById(artistId)
                .orElseGet(() -> {
                    ArtistDto deezerArtist = this.restClient.get()
                            .uri("/artist/{id}", artistId)
                            .retrieve()
                            .body(ArtistDto.class);

                    if (deezerArtist == null) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Artista non trovato su Deezer");
                    }

                    Artist newArtist = new Artist();
                    newArtist.setId(artistId);
                    newArtist.setName(deezerArtist.name());
                    newArtist.setImageUrl(deezerArtist.imageUrl());
                    return artistRepository.save(newArtist);
                });

        // Recuperiamo lo storico locale per il controllo anti-duplicati durante l'ingestione dell'API
        List<Concert> existingLocalConcerts = concertRepository.findByArtistIdOrderByDateDesc(artistId);

        // 2. Interroghiamo Setlist.fm applicando i filtri di pagina e città remoti
        try {
            String uri = "/search/setlists?artistName=" + artist.getName() + "&p=" + page;

            if (cityFilter != null && !cityFilter.isBlank()) {
                uri += "&cityName=" + cityFilter.trim();
            }

            SetlistResponseDto response = this.setlistRestClient.get()
                    .uri(uri)
                    .header("x-api-key", this.apiKey)
                    .retrieve()
                    .body(SetlistResponseDto.class);

            if (response != null && response.setlist() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

                for (SetlistResponseDto.SetlistDto setlistDto : response.setlist()) {
                    LocalDate eventDate = LocalDate.parse(setlistDto.eventDate(), formatter);
                    String venueName = setlistDto.venue().name();

                    // Verifica duplicato in memoria per non intasare il database
                    boolean exists = existingLocalConcerts.stream()
                            .anyMatch(c -> c.getDate().equals(eventDate) && c.getVenue().equalsIgnoreCase(venueName));

                    if (!exists) {
                        Concert newConcert = new Concert();
                        newConcert.setDate(eventDate);
                        newConcert.setVenue(venueName);
                        newConcert.setCity(setlistDto.venue().city().name() + " (" + setlistDto.venue().city().country().code() + ")");
                        newConcert.setName(venueName); // Pulito dal "Live @", usiamo il nome del locale
                        newConcert.setArtist(artist);

                        concertRepository.save(newConcert);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Nota: Setlist.fm non ha restituito dati. Uso fallback locale: " + e.getMessage());

            // Se siamo a pagina 1, non abbiamo filtri e il DB è vuoto, generiamo i dati dimostrativi nel DB
            if (page == 1 && (cityFilter == null || cityFilter.isBlank()) && existingLocalConcerts.isEmpty()) {
                generateFallbackConcerts(artist);
            }
        }

        // 🌟 PAGINAZIONE ARCHITETTURALE DIRETTAMENTE SU POSTGRES
        // Spring conta le pagine partendo da 0, quindi convertiamo la pagina del frontend (page - 1)
        Pageable pageable = PageRequest.of(page - 1, 20, Sort.by("date").descending());
        Page<Concert> dbPage;

        // Lasciamo che sia Postgres a fare il lavoro pesante di filtraggio (LIMIT / OFFSET)
        if (cityFilter != null && !cityFilter.isBlank()) {
            dbPage = concertRepository.findByArtistIdAndCityContainingIgnoreCase(artistId, cityFilter.trim(), pageable);
        } else {
            dbPage = concertRepository.findByArtistId(artistId, pageable);
        }

        // Estraiamo la lista dei soli 20 concerti della pagina corrente
        List<Concert> finalConcerts = dbPage.getContent();

        // 3. Mappatura finale nel DTO per Angular
        List<ArtistPageResponseDto.ConcertDto> concertDtos = finalConcerts.stream()
                .map(c -> new ArtistPageResponseDto.ConcertDto(
                        c.getId(),
                        c.getName(),
                        c.getDate(),
                        c.getVenue(),
                        c.getCity(),
                        c.getTicketUrl(),
                        c.getImageUrl()
                ))
                .toList();

        return new ArtistPageResponseDto(artist.getId(), artist.getName(), artist.getImageUrl(), concertDtos);
    }

    // Genera dati reali fasulli se la connessione esterna fallisce (Salvati nel DB per essere paginati correttamente)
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
package com.example.bootleg.controller;

import com.example.bootleg.dto.ArtistCreateRequestDto;
import com.example.bootleg.dto.ArtistDto;
import com.example.bootleg.dto.ArtistPageResponseDto;
import com.example.bootleg.dto.ArtistSummaryDto;
import com.example.bootleg.model.Artist;
import com.example.bootleg.service.ArtistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artists")
@CrossOrigin(origins = "http://localhost:4200")
public class ArtistController {

    private final ArtistService artistService;

    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }

    // POST
    @PostMapping
    public ArtistSummaryDto create(@Valid @RequestBody ArtistCreateRequestDto dto) {
        return toDto(artistService.createArtist(dto));
    }

    // GET ALL
    @GetMapping
    public List<ArtistSummaryDto> getAll() {
        return artistService.getAllArtists()
                .stream()
                .map(this::toDto)
                .toList();
    }

    // GET RICERCA DEEZER
    @GetMapping("/search")
    public ResponseEntity<List<ArtistDto>> search(@RequestParam String q) {
        return ResponseEntity.ok(artistService.searchArtists(q));
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ArtistSummaryDto getById(@PathVariable Long id) {
        return toDto(artistService.getArtistById(id));
    }

    // GET PAGINA COMPLETA CON CONCERTI (L'endpoint che cercavi!)
    @GetMapping("/{id}/page")
    public ResponseEntity<ArtistPageResponseDto> getArtistPage(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(required = false) String city
    ) {
        ArtistPageResponseDto data = artistService.getArtistPageData(id, page, city);
        return ResponseEntity.ok(data);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ArtistSummaryDto update(
            @PathVariable Long id,
            @Valid @RequestBody ArtistCreateRequestDto dto
    ) {
        return toDto(artistService.updateArtist(id, dto));
    }

    // DELETE
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        artistService.deleteArtist(id);
    }

    private ArtistSummaryDto toDto(Artist artist) {
        ArtistSummaryDto dto = new ArtistSummaryDto();
        dto.setId(artist.getId());
        dto.setName(artist.getName());
        return dto;
    }
}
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
    public ArtistSummaryDto create(
            @Valid @RequestBody ArtistCreateRequestDto dto
    ) {
        return toDto(artistService.createArtist(dto));
    }

    // GET

    // restituisce tutti gli artisti

    @GetMapping
    public List<ArtistSummaryDto> getAll() {
        return artistService.getAllArtists()
                .stream()
                .map(this::toDto)
                .toList();
    }


    // GET PER LA RICERCA ARTISTI SU DEEZER

    @GetMapping("/search")
    public ResponseEntity<List<ArtistDto>> search(@RequestParam String q) {
        return ResponseEntity.ok(artistService.searchArtists(q));
    }


    // restituisce un artista in base all id ricevuto

    @GetMapping("/{id}")
    public ArtistSummaryDto getById(@PathVariable Long id) {
        return toDto(artistService.getArtistById(id));
    }


    @GetMapping("/{id}/page")
    public ResponseEntity<ArtistPageResponseDto> getArtistPage(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,                //  Default pagina 1
            @RequestParam(required = false) String city                 //  Città opzionale
    ) {
        ArtistPageResponseDto data = artistService.getArtistPageData(id, page, city);
        return ResponseEntity.ok(data);
    }


/*
    // restituisce le canzoni di un certo artista
    @GetMapping("/{id}")
    public List<Song> getSongByArtistId(@PathVariable Long id) {
        return artistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("canzoni non trovate"));
    }
*/



    // DELETE



    /*
    // DELETE

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        artistRepository.deleteById(id);
    }




    // UPDATE

    @PutMapping("/{id}")
    public Artist update(
            @PathVariable Long id,
            @RequestBody Artist updated
    ) {
        Artist c = artistRepository.findById(id).orElseThrow();
        c.setName(updated.getName());
        return artistRepository.save(c);
    }


     */




    // UPDATE
    @PutMapping("/{id}")
    public ArtistSummaryDto update(
            @PathVariable Long id,
            @Valid @RequestBody ArtistCreateRequestDto dto
    ) {
        return toDto(artistService.updateArtist(id, dto));
    }

    // DELETE
    // TODO : SE CANCELLO L'ARTISTA, SI DEVONO CANCELLARE ANCHE LE CANZONI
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


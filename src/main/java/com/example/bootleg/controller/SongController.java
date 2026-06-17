package com.example.bootleg.controller;

import com.example.bootleg.dto.AlbumDto;
import com.example.bootleg.dto.ArtistSummaryDto;
import jakarta.validation.Valid;

import com.example.bootleg.dto.SongCreateRequestDto;
import com.example.bootleg.dto.SongResponseDto;
import com.example.bootleg.model.Song;
import com.example.bootleg.service.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/songs")
@CrossOrigin(origins = "http://localhost:4200")
public class SongController {


    @Autowired
    // private SongRepository songRepository;
    // ora che ho messo il service non serve più il repository
    // il controller parla con service e non direttamente col repository

    private final SongService songService;


    public SongController(SongService songService) {
        this.songService = songService;
    }

    // POST

    @PostMapping
    public SongResponseDto create(
            @Valid @RequestBody SongCreateRequestDto dto
    ) {
        Song song = songService.createSong(dto);
        return toDto(song);
    }

    private SongResponseDto toDto(Song song) {
        SongResponseDto dto = new SongResponseDto();
        dto.setId(song.getId());
        dto.setTitle(song.getTitle());
        dto.setDurationSeconds(song.getDurationSeconds());
        dto.setTrackNumber(song.getTrackNumber());

        List<ArtistSummaryDto> artists = song.getArtists()
                .stream()
                .map(a -> {
                    ArtistSummaryDto adto = new ArtistSummaryDto();
                    adto.setId(a.getId());
                    adto.setName(a.getName());
                    return adto;
                })
                .toList();

        dto.setArtists(artists);



        if (song.getAlbum() != null) {
            AlbumDto albumDto = new AlbumDto();

            albumDto.setId(song.getAlbum().getId());
            albumDto.setName(song.getAlbum().getName());
            albumDto.setReleaseDate(song.getAlbum().getReleaseDate());
            albumDto.setCoverUrl(song.getAlbum().getCoverUrl());

            // artisti dell'album
            List<ArtistSummaryDto> albumArtists = song.getAlbum().getArtists()
                    .stream()
                    .map(a -> {
                        ArtistSummaryDto adto = new ArtistSummaryDto();
                        adto.setId(a.getId());
                        adto.setName(a.getName());
                        return adto;
                    })
                    .toList();

            albumDto.setArtists(albumArtists);
            dto.setAlbum(albumDto);
        }

        return dto;
    }


    // GET

    // restituisce tutte le canzoni
    @GetMapping
    public List<SongResponseDto> getAll() {
        return songService.getAllSongs()
                .stream()
                .map(this::toDto)
                .toList();
    }


    // restituisce una canzone in base all id ricevuto
    @GetMapping("/{id}")
    public SongResponseDto getById(@PathVariable Long id) {
        Song song = songService.getSongById(id);
        return toDto(song);
    }


    @GetMapping("/search")
    public List<SongResponseDto> searchByTitle(@RequestParam String title) {
        return songService.searchByTitle(title)
                .stream()
                .map(this::toDto)
                .toList();
    }


    // DELETE

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        songService.deleteSong(id);
    }


    // UPDATE

    // quando faccio update, devo passare tutti i campi della canzone, se volessi
    // fare che passo ad esempio solo l'update della durata, dovrei fare
    // un dto apposito (e usare PATCH e non update)
    @PutMapping("/{id}")
    public SongResponseDto update(
            @PathVariable Long id,
            @Valid @RequestBody SongCreateRequestDto dto
    ) {
        Song updated = songService.updateSong(id, dto);
        return toDto(updated);
    }



}


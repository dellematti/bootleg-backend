package com.example.bootleg.controller;

import com.example.bootleg.dto.AlbumCreateRequestDto;
import com.example.bootleg.dto.AlbumDto;
import com.example.bootleg.dto.ArtistSummaryDto;
import com.example.bootleg.dto.SongResponseDto;
import com.example.bootleg.model.Album;
import com.example.bootleg.model.Song;
import com.example.bootleg.service.AlbumService;
import com.example.bootleg.service.SongService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/albums")
@CrossOrigin(origins = "http://localhost:4200")
public class AlbumController {

    private final AlbumService albumService;
    private final SongService songService;

    public AlbumController(AlbumService albumService, SongService songService) {
        this.albumService = albumService;
        this.songService = songService;
    }


    // POST

    @PostMapping
    public AlbumDto create(
            @Valid @RequestBody AlbumCreateRequestDto dto
    ) {
        Album album = albumService.createAlbum(dto);
        return toDto(album);
    }


    // GET ALL

    @GetMapping
    public List<AlbumDto> getAll() {
        return albumService.getAllAlbums()
                .stream()
                .map(this::toDto)
                .toList();
    }

    // GET BY ID

    @GetMapping("/{id}")
    public AlbumDto getById(@PathVariable Long id) {
        Album album = albumService.getAlbumById(id);
        return toDto(album);
    }

    // Get album 's songs by id
    @GetMapping("/{id}/songs")
    public List<SongResponseDto> getSongsByAlbum(@PathVariable Long id) {

        return songService.getSongsByAlbum(id)
                .stream()
                .map(this::toSongDto)
                .toList();
    }

    // get search per nome

    @GetMapping("/search")
    public List<AlbumDto> searchByName(@RequestParam String name) {
        return albumService.searchByName(name)
                .stream()
                .map(this::toDto)
                .toList();
    }

    // DELETE

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        albumService.deleteAlbum(id);
    }

    // UPDATE

    @PutMapping("/{id}")
    public AlbumDto update(
            @PathVariable Long id,
            @Valid @RequestBody AlbumCreateRequestDto dto
    ) {
        Album updated = albumService.updateAlbum(id, dto);
        return toDto(updated);
    }

    // MAPPER

    private AlbumDto toDto(Album album) {
        AlbumDto dto = new AlbumDto();

        dto.setId(album.getId());
        dto.setName(album.getName());
        dto.setReleaseDate(album.getReleaseDate());
        dto.setCoverUrl(album.getCoverUrl());

        List<ArtistSummaryDto> artists = album.getArtists()
                .stream()
                .map(a -> {
                    ArtistSummaryDto adto = new ArtistSummaryDto();
                    adto.setId(a.getId());
                    adto.setName(a.getName());
                    return adto;
                })
                .toList();

        dto.setArtists(artists);

        return dto;
    }


    // per restituire tutte le canzoni di un album, mettere in un mapper
    private SongResponseDto toSongDto(Song song) {
        SongResponseDto dto = new SongResponseDto();

        dto.setId(song.getId());
        dto.setTitle(song.getTitle());
        dto.setDurationSeconds(song.getDurationSeconds());
        dto.setTrackNumber(song.getTrackNumber());

        // artisti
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

        return dto;
    }


}

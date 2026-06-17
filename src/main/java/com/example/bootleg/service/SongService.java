package com.example.bootleg.service;

import com.example.bootleg.dto.SongCreateRequestDto;
import com.example.bootleg.model.Album;
import com.example.bootleg.model.Artist;
import com.example.bootleg.model.Song;
import com.example.bootleg.repository.AlbumRepository;
import com.example.bootleg.repository.ArtistRepository;
import com.example.bootleg.repository.SongRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SongService {

    private final SongRepository songRepository;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;

    public SongService(SongRepository songRepository,
                       ArtistRepository artistRepository,
                       AlbumRepository albumRepository) {
        this.songRepository = songRepository;
        this.artistRepository = artistRepository;
        this.albumRepository = albumRepository;
    }

    // get canzoni

    // restituisce le canzoni con gli artisti collegati
    @Transactional(readOnly = true)
    public List<Song> getAllSongs() {
        return songRepository.findAll();
    }


    @Transactional(readOnly = true)
    public Song getSongById(Long id) {
        return songRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Canzone non trovata"
                        )
                );
    }


    @Transactional(readOnly = true)
    public List<Song> searchByTitle(String title) {
        return songRepository.findByTitleContainingIgnoreCase(title);
    }


    // GET tutte le canzoni di un album specifico

    @Transactional(readOnly = true)
    public List<Song> getSongsByAlbum(Long albumId) {

        if (!albumRepository.existsById(albumId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Album non trovato"
            );
        }
        return songRepository.findByAlbumIdOrderByTrackNumberAsc(albumId);
    }


        //delete

    @Transactional
    public void deleteSong(Long id) {
        if (!songRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Canzone non trovata"
            );
        }
        songRepository.deleteById(id);
    }

    // post


    // crea la canzone, post
    @Transactional
    public Song createSong(SongCreateRequestDto dto) {

        if (dto.getArtistIds() == null || dto.getArtistIds().isEmpty()) {
            throw new IllegalArgumentException(
                    "A song must have at least one artist"
            );
        }

        Set<Artist> artists = new HashSet<>(
                artistRepository.findAllById(dto.getArtistIds())
        );

        Album album = albumRepository.findById(dto.getAlbumId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Album non trovato"
                        )
                );


        if (artists.size() != dto.getArtistIds().size()) {
            throw new IllegalArgumentException(
                    "One or more artists not found"
            );
        }

        // invece dei set
        Song song = Song.builder()
                .title(dto.getTitle())
                .durationSeconds(dto.getDurationSeconds())
                .artists(artists)
                .album(album)
                .trackNumber(dto.getTrackNumber())
                .build();

        return songRepository.save(song);
    }


    // update
    @Transactional
    public Song updateSong(Long id, SongCreateRequestDto dto) {

        // recupero la song esistente
        Song song = songRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Canzone non trovata"
                        )
                );

        // aggiorno i campi semplici
        song.setTitle(dto.getTitle());
        song.setDurationSeconds(dto.getDurationSeconds());

        // aggiorno gli artisti (obbligatori nel modello)
        Set<Artist> artists = new HashSet<>(
                artistRepository.findAllById(dto.getArtistIds())
        );

        if (artists.size() != dto.getArtistIds().size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Uno o più artisti non esistono"
            );
        }

        song.setArtists(artists);


        Album album = albumRepository.findById(dto.getAlbumId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Album non trovato"
                        )
                );

        song.setAlbum(album);
        song.setTrackNumber(dto.getTrackNumber());


        // salvo e ritorno la song aggiornata
        return songRepository.save(song);
    }




}
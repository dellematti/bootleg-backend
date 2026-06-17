package com.example.bootleg.service;


import com.example.bootleg.dto.AlbumCreateRequestDto;
import com.example.bootleg.model.Album;
import com.example.bootleg.model.Artist;
import com.example.bootleg.repository.AlbumRepository;
import com.example.bootleg.repository.ArtistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;

    public AlbumService(AlbumRepository albumRepository,
                        ArtistRepository artistRepository) {
        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
    }


    // get Album
    @Transactional(readOnly = true)
    public List<Album> getAllAlbums() {
        return albumRepository.findAll();
    }


    @Transactional(readOnly = true)
    public Album getAlbumById(Long id) {
        return albumRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Album non trovato"
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<Album> searchByName(String name) {
        return albumRepository.findByNameContainingIgnoreCase(name);
    }


/*
    // POST

    public Album createAlbum(CreateAlbumDTO dto) {

        Album album = new Album();
        album.setName(dto.getName());
        album.setReleaseDate(dto.getReleaseDate());

        Set<Artist> artists = new HashSet<>(
                artistRepository.findAllById(dto.getArtistIds())
        );

        album.setArtists(artists);

        return albumRepository.save(album);
    }


 */

    //delete

    @Transactional
    public void deleteAlbum(Long id) {
        if (!albumRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Album non trovato"
            );
        }
        albumRepository.deleteById(id);
    }

    // post


    // crea l album, post
    @Transactional
    public Album createAlbum(AlbumCreateRequestDto dto) {

        if (dto.getArtistIds() == null || dto.getArtistIds().isEmpty()) {
            throw new IllegalArgumentException(
                    "A song must have at least one artist"
            );
        }

        Set<Artist> artists = new HashSet<>(
                artistRepository.findAllById(dto.getArtistIds())
        );

        if (artists.size() != dto.getArtistIds().size()) {
            throw new IllegalArgumentException(
                    "One or more artists not found"
            );
        }

        // invece dei set
        Album album = Album.builder()
                .name(dto.getName())
                .releaseDate(dto.getReleaseDate())
                .artists(artists)
                .coverUrl(dto.getCoverUrl())
                .build();

        return albumRepository.save(album);
    }


    // update
    @Transactional
    public Album updateAlbum(Long id, AlbumCreateRequestDto dto) {

        // recupero l album esistente
        Album album = albumRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Album non trovato"
                        )
                );

        // aggiorno i campi semplici
        album.setName(dto.getName());
        album.setCoverUrl(dto.getCoverUrl());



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

        album.setArtists(artists);

        // salvo e ritorno la song aggiornata
        return albumRepository.save(album);
    }







}
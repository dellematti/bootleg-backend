package com.example.bootleg.dto;


import com.fasterxml.jackson.annotation.JsonAlias;

// esiste già un dto per artist, questo sarà per usarlo con deezer, quello finale sarà lui e
// cancellerò gli altri due dto
//
// DTO per mappare il singolo artista di Deezer
public record ArtistDto(
        Long id,
        String name,
        @JsonAlias("picture_medium") String imageUrl
) {}
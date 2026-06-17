package com.example.bootleg.dto;

import java.util.List;

// altro Dto per artist
// DTO per mappare la risposta di ricerca di Deezer
public record DeezerSearchResponse(List<ArtistDto> data) {}

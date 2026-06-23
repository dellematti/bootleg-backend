package com.example.bootleg.dto;

import java.time.LocalDate;
import java.util.List;

public record ArtistPageResponseDto(
        Long id,
        String name,
        String imageUrl,
        List<ConcertDto> concerts
){
    public record ConcertDto(
            Long id,
            String name,
            LocalDate date,
            String venue,
            String city,
            String setlistId,
            String ticketUrl,
            String imageUrl
    ) {}
}
package com.example.bootleg.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserConcertResponseDto(
        Long id,
        Long concertId,
        String concertName,
        LocalDate concertDate,
        String venue,
        String city,
        String imageUrl,
        String ticketUrl,
        boolean attended,
        Integer rating,
        String review,
        String artistName,
        LocalDateTime reviewedAt
) {
}

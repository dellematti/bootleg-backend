package com.example.bootleg.dto;

// dto per i dati degli eventi futuri, tramite l'api di ticketmaster
public record EventDto(
        String id,
        String name,
        String date,
        String city,
        String venue,
        String imageUrl,
        String ticketUrl
) {}

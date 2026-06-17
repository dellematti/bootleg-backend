package com.example.bootleg.dto;

import java.util.List;

public record SetlistResponseDto(
        List<SetlistDto> setlist,
        int total,
        int itemsPerPage
) {
    public record SetlistDto(
            String id,
            String eventDate, // Arriva in formato "GG-MM-AAAA"
            VenueDto venue
    ) {}

    public record VenueDto(
            String name,
            CityDto city
    ) {}

    public record CityDto(
            String name,
            CountryDto country
    ) {}

    public record CountryDto(
            String name,
            String code
    ) {}
}

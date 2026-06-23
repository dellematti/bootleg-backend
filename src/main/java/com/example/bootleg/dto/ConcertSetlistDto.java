package com.example.bootleg.dto;

import java.time.LocalDate;
import java.util.List;

public class ConcertSetlistDto {
    private Long id;
    private String setlistId;
    private String name;
    private String artistName;
    private LocalDate date;
    private String venue;
    private String city;
    private List<SetDto> sets;

    public ConcertSetlistDto() {}

    public ConcertSetlistDto(Long id, String setlistId, String name, String artistName,
                             LocalDate date, String venue, String city, List<SetDto> sets) {
        this.id = id;
        this.setlistId = setlistId;
        this.name = name;
        this.artistName = artistName;
        this.date = date;
        this.venue = venue;
        this.city = city;
        this.sets = sets;
    }

    // --- Getter e Setter ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSetlistId() { return setlistId; }
    public void setSetlistId(String setlistId) { this.setlistId = setlistId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public List<SetDto> getSets() { return sets; }
    public void setSets(List<SetDto> sets) { this.sets = sets; }

    // --- Sotto-DTO per i Blocchi della scaletta (es. Main Set, Bis) ---
    public static class SetDto {
        private String name;
        private List<SongDto> songs;

        public SetDto() {}

        public SetDto(String name, List<SongDto> songs) {
            this.name = name;
            this.songs = songs;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public List<SongDto> getSongs() { return songs; }
        public void setSongs(List<SongDto> songs) { this.songs = songs; }
    }

    // --- Sotto-DTO per le Singole Canzoni ---
    public static class SongDto {
        private String name;

        public SongDto() {}

        public SongDto(String name) {
            this.name = name;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}
package com.example.bootleg.model;


import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "concerts")
public class Concert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // Es: "The Tour 2024" o "Caribou Live @ Alcatraz"

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private String venue; // Il locale (es: Alcatraz, San Siro)

    @Column(nullable = false)
    private String city;

    @Column(unique = true)
    private String setlistId;

    private String ticketUrl; // Opzionale, per i concerti futuri
    private String imageUrl;  // Opzionale, la locandina del tour

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    // Getter e Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getSetlistId() { return setlistId; }
    public void setSetlistId(String setlistId) { this.setlistId = setlistId; }
    public String getTicketUrl() { return ticketUrl; }
    public void setTicketUrl(String ticketUrl) { this.ticketUrl = ticketUrl; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Artist getArtist() { return artist; }
    public void setArtist(Artist artist) { this.artist = artist; }
}

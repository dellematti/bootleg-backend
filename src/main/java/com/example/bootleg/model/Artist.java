package com.example.bootleg.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "artists")
public class Artist {

    @Id // Usiamo l'ID di Deezer come Chiave Primaria
    private Long id;

    @Column(nullable = false)
    private String name;

    private String imageUrl;

    // Relazione: un artista ha molti concerti nel nostro DB
    @OneToMany(mappedBy = "artist", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Concert> concerts;

    // Getter e Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public List<Concert> getConcerts() { return concerts; }
    public void setConcerts(List<Concert> concerts) { this.concerts = concerts; }
}
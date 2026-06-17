package com.example.bootleg.model;



import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
public class Song {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private int durationSeconds;

/*
    @ManyToOne
    @JoinColumn(name = "artist_id")
    private Artist artist;

*/

    // questo per le canzoni con i featuring, le canzoni hanno più artisti
    @ManyToMany
    @JoinTable(
            name = "song_artist",
            joinColumns = @JoinColumn(name = "song_id"),
            inverseJoinColumns = @JoinColumn(name = "artist_id")
    )
    private Set<Artist> artists = new HashSet<>();



    @ManyToOne
    private Album album;

    @NotNull
    private Integer trackNumber; // numero all'interno dell'album





    public Song() {

    }
}


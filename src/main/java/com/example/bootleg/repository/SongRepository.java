package com.example.bootleg.repository;


import com.example.bootleg.model.Song;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SongRepository extends JpaRepository<Song, Long> {


    @EntityGraph(attributePaths = "artists")
    List<Song> findByTitleContainingIgnoreCase(String title);

    @EntityGraph(attributePaths = "artists")
    List<Song> findAll();

    @EntityGraph(attributePaths = "artists")
    Optional<Song> findById(Long id);

    // per avere tutte le canzoni di un album, qui o in albumRepo ?
    List<Song> findByAlbumIdOrderByTrackNumberAsc(Long albumId);

}

package com.example.bootleg.repository;

import com.example.bootleg.model.Concert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ConcertRepository extends JpaRepository<Concert, Long> {

    // Questo metodo serve ancora per i controlli rapidi
    List<Concert> findByArtistIdOrderByDateDesc(Long artistId);

    // : Cerca, filtra per città e pagina DIRETTAMENTE in SQL
    Page<Concert> findByArtistIdAndCityContainingIgnoreCase(Long artistId, String city, Pageable pageable);

    //  pagina semplicemente i concerti dell'artista
    Page<Concert> findByArtistId(Long artistId, Pageable pageable);
}
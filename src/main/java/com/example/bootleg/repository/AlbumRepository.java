package com.example.bootleg.repository;

import com.example.bootleg.model.Album;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlbumRepository extends JpaRepository<Album, Long> {

    List<Album> findByNameContainingIgnoreCase(String Name);

}

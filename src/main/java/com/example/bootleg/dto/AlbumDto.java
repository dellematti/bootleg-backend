package com.example.bootleg.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

import java.util.List;

@Getter
@Setter
public class AlbumDto {


    private Long id;
    private String name;
    private LocalDate releaseDate;
    private String coverUrl;

    private List<ArtistSummaryDto> artists;


}

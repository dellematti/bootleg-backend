package com.example.bootleg.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SongResponseDto {

    private Long id;
    private String title;
    private int durationSeconds;

    // questo dto ha sempre al suo interno anche gli artisti della canzone
    // potrei farne anche uno senza, ma al momento non metto get a disposizione
    // che restituiscano la canzone senza l'artista che l'ha fatta
    private List<ArtistSummaryDto> artists;

    private AlbumDto album;

    private Integer trackNumber;

}

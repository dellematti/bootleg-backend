package com.example.bootleg.dto;

import lombok.Getter;
import lombok.Setter;


//dto di risposta, usato sia nei get degli artisti che in quelli delle canzoni
@Getter
@Setter
public class ArtistSummaryDto {
    private Long id;
    private String name;
}


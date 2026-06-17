package com.example.bootleg.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ArtistCreateRequestDto {

    @NotBlank
    private String name;
}

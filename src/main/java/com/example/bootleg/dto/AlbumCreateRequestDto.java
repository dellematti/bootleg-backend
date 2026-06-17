package com.example.bootleg.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
public class AlbumCreateRequestDto {
    @NotBlank
    private String name;

    @NotNull
    @PastOrPresent
    private LocalDate releaseDate;

    // per ora non metto immagine obbligatoria
    private String coverUrl;

    @NotEmpty
    private Set<Long> artistIds;

}

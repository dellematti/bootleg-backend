package com.example.bootleg.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class SongCreateRequestDto {

    @NotBlank
    private String title;

    @Positive
    private int durationSeconds;

    @NotEmpty
    private Set<Long> artistIds;


    @NotNull
    @Positive
    private Long albumId;

    @NotNull
    private Integer trackNumber;


}

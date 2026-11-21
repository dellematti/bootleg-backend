package com.example.bootleg.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class    UserConcertRequestDto {

    @NotNull
    private Long concertId;

    private Boolean attended;

    @Min(1)
    @Max(5)
    private Integer rating;

    @Size(max = 2000)
    private String review;

    public UserConcertRequestDto() {
    }

}

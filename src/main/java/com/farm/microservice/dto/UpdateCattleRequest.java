package com.farm.microservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateCattleRequest(
        @NotBlank String tagNumber,
        @NotBlank String name,
        String breed,
        @NotNull LocalDate birthDate,
        String fieldId,
        @Valid @NotNull LocationPointDto lastKnownLocation
) {
}


package com.farm.microservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record UpdateFieldRequest(
        @NotBlank String name,
        String description,
        @NotNull @DecimalMin("0.0") BigDecimal areaHectares,
        @Valid @NotNull LocationPointDto centerLocation,
        @Valid @NotNull List<LocationPointDto> boundaryCoordinates
) {
}


package com.farm.microservice.dto;

import com.farm.microservice.domain.CropType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCropRequest(
        @NotNull CropType cropType,
        @NotNull LocalDate plantDate,
        LocalDate collectDate,
        @NotBlank String fieldId,
        @DecimalMin("0.0") BigDecimal revenue
) {
}


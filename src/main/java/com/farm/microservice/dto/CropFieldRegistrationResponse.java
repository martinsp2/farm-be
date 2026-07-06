package com.farm.microservice.dto;

import com.farm.microservice.domain.CropType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record CropFieldRegistrationResponse(
        Instant registeredAt,
        String cropId,
        CropType cropType,
        LocalDate plantDate,
        LocalDate collectDate,
        Integer plantYear,
        String fieldId,
        String fieldName,
        BigDecimal revenue
) {
}


package com.farm.microservice.dto;

import com.farm.microservice.domain.CropType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CropResponse(
        String id,
        CropType cropType,
        LocalDate plantDate,
        LocalDate collectDate,
        Integer plantYear,
        String fieldId,
        String fieldName,
        BigDecimal revenue,
        List<CropFieldRegistrationResponse> fieldRegistrations
) {
}


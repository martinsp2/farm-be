package com.farm.microservice.dto;

import java.time.LocalDate;
import java.util.List;

public record CattleResponse(
        String id,
        String tagNumber,
        String name,
        String breed,
        LocalDate birthDate,
        String fieldId,
        LocationPointDto lastKnownLocation,
        List<String> imageUrls,
        List<CattleMovementResponse> fieldMovements
) {
}


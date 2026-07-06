package com.farm.microservice.dto;

import java.math.BigDecimal;
import java.util.List;

public record FieldResponse(
        String id,
        String name,
        String description,
        BigDecimal areaHectares,
        LocationPointDto centerLocation,
        List<LocationPointDto> boundaryCoordinates,
        List<String> imageUrls,
        List<CropFieldRegistrationResponse> cropRegistrations
) {
}


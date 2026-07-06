package com.farm.microservice.mapper;

import com.farm.microservice.domain.Cattle;
import com.farm.microservice.domain.CattleFieldMovement;
import com.farm.microservice.domain.GeoPoint;
import com.farm.microservice.dto.CattleResponse;
import com.farm.microservice.dto.CattleMovementResponse;
import com.farm.microservice.dto.CreateCattleRequest;
import com.farm.microservice.dto.LocationPointDto;
import com.farm.microservice.dto.UpdateCattleRequest;

public final class CattleMapper {

    private CattleMapper() {
    }

    public static Cattle toEntity(CreateCattleRequest request) {
        Cattle cattle = new Cattle();
        cattle.setTagNumber(request.tagNumber());
        cattle.setName(request.name());
        cattle.setBreed(request.breed());
        cattle.setBirthDate(request.birthDate());
        cattle.setFieldId(normalizeFieldId(request.fieldId()));
        cattle.setLastKnownLocation(toGeoPoint(request.lastKnownLocation()));
        return cattle;
    }

    public static void updateEntity(Cattle cattle, UpdateCattleRequest request) {
        cattle.setTagNumber(request.tagNumber());
        cattle.setName(request.name());
        cattle.setBreed(request.breed());
        cattle.setBirthDate(request.birthDate());
        cattle.setFieldId(normalizeFieldId(request.fieldId()));
        cattle.setLastKnownLocation(toGeoPoint(request.lastKnownLocation()));
    }

    public static CattleResponse toResponse(Cattle cattle) {
        return new CattleResponse(
                cattle.getId(),
                cattle.getTagNumber(),
                cattle.getName(),
                cattle.getBreed(),
                cattle.getBirthDate(),
                cattle.getFieldId(),
                toLocationPoint(cattle.getLastKnownLocation()),
                cattle.getImageUrls(),
                cattle.getFieldMovements().stream().map(CattleMapper::toMovementResponse).toList()
        );
    }

    public static CattleMovementResponse toMovementResponse(CattleFieldMovement movement) {
        return new CattleMovementResponse(
                movement.getMovedAt(),
                movement.getFromFieldId(),
                movement.getFromFieldName(),
                movement.getToFieldId(),
                movement.getToFieldName()
        );
    }

    private static GeoPoint toGeoPoint(LocationPointDto dto) {
        return new GeoPoint(dto.latitude(), dto.longitude());
    }

    private static LocationPointDto toLocationPoint(GeoPoint point) {
        return new LocationPointDto(point.getLatitude(), point.getLongitude());
    }

    private static String normalizeFieldId(String fieldId) {
        return fieldId == null || fieldId.isBlank() ? null : fieldId;
    }
}


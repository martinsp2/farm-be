package com.farm.microservice.mapper;

import com.farm.microservice.domain.Field;
import com.farm.microservice.domain.CropFieldRegistration;
import com.farm.microservice.domain.GeoPoint;
import com.farm.microservice.dto.CreateFieldRequest;
import com.farm.microservice.dto.CropFieldRegistrationResponse;
import com.farm.microservice.dto.FieldResponse;
import com.farm.microservice.dto.LocationPointDto;
import com.farm.microservice.dto.UpdateFieldRequest;

import java.util.List;
import java.util.Optional;

public final class FieldMapper {

    private FieldMapper() {
    }

    public static Field toEntity(CreateFieldRequest request) {
        Field field = new Field();
        field.setName(request.name());
        field.setDescription(request.description());
        field.setAreaHectares(request.areaHectares());
        field.setCenterLocation(toGeoPoint(request.centerLocation()));
        field.setBoundaryCoordinates(toGeoPoints(request.boundaryCoordinates()));
        return field;
    }

    public static void updateEntity(Field field, UpdateFieldRequest request) {
        field.setName(request.name());
        field.setDescription(request.description());
        field.setAreaHectares(request.areaHectares());
        field.setCenterLocation(toGeoPoint(request.centerLocation()));
        field.setBoundaryCoordinates(toGeoPoints(request.boundaryCoordinates()));
    }

    public static FieldResponse toResponse(Field field) {
        return new FieldResponse(
                field.getId(),
                field.getName(),
                field.getDescription(),
                field.getAreaHectares(),
                toLocationPoint(field.getCenterLocation()),
                toLocationPoints(Optional.ofNullable(field.getBoundaryCoordinates()).orElse(List.of())),
                Optional.ofNullable(field.getImageUrls()).orElse(List.of()),
                Optional.ofNullable(field.getCropRegistrations()).orElse(List.of())
                        .stream()
                        .map(FieldMapper::toResponse)
                        .toList()
        );
    }

    public static CropFieldRegistrationResponse toResponse(CropFieldRegistration registration) {
        return new CropFieldRegistrationResponse(
                registration.getRegisteredAt(),
                registration.getCropId(),
                registration.getCropType(),
                registration.getPlantDate(),
                registration.getCollectDate(),
                registration.getPlantYear(),
                registration.getFieldId(),
                registration.getFieldName(),
                registration.getRevenue()
        );
    }

    private static GeoPoint toGeoPoint(LocationPointDto dto) {
        return new GeoPoint(dto.latitude(), dto.longitude());
    }

    private static List<GeoPoint> toGeoPoints(List<LocationPointDto> points) {
        return points.stream().map(FieldMapper::toGeoPoint).toList();
    }

    private static LocationPointDto toLocationPoint(GeoPoint geoPoint) {
        return new LocationPointDto(geoPoint.getLatitude(), geoPoint.getLongitude());
    }

    private static List<LocationPointDto> toLocationPoints(List<GeoPoint> points) {
        return points.stream().map(FieldMapper::toLocationPoint).toList();
    }
}


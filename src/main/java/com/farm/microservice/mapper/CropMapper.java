package com.farm.microservice.mapper;

import com.farm.microservice.domain.Crop;
import com.farm.microservice.domain.CropFieldRegistration;
import com.farm.microservice.dto.CreateCropRequest;
import com.farm.microservice.dto.CropFieldRegistrationResponse;
import com.farm.microservice.dto.CropResponse;
import com.farm.microservice.dto.UpdateCropRequest;
import com.farm.microservice.dto.FieldResponse;

import java.util.List;
import java.util.Optional;
import java.time.Instant;

public final class CropMapper {

    private CropMapper() {
    }

    public static Crop toEntity(CreateCropRequest request) {
        Crop crop = new Crop();
        apply(crop, request.cropType(), request.plantDate(), request.collectDate(), request.fieldId(), request.revenue());
        return crop;
    }

    public static void updateEntity(Crop crop, UpdateCropRequest request) {
        apply(crop, request.cropType(), request.plantDate(), request.collectDate(), request.fieldId(), request.revenue());
    }

    public static CropResponse toResponse(Crop crop, FieldResponse currentField) {
        return new CropResponse(
                crop.getId(),
                crop.getCropType(),
                crop.getPlantDate(),
                crop.getCollectDate(),
                crop.getPlantDate() != null ? crop.getPlantDate().getYear() : null,
                crop.getFieldId(),
                currentField != null ? currentField.name() : null,
                crop.getRevenue(),
                Optional.ofNullable(crop.getFieldRegistrations()).orElse(List.of())
                        .stream()
                        .map(CropMapper::toResponse)
                        .toList()
        );
    }

    public static CropFieldRegistration toRegistration(Crop crop, FieldResponse field) {
        CropFieldRegistration registration = new CropFieldRegistration();
        registration.setRegisteredAt(Instant.now());
        registration.setCropId(crop.getId());
        registration.setCropType(crop.getCropType());
        registration.setPlantDate(crop.getPlantDate());
        registration.setCollectDate(crop.getCollectDate());
        registration.setPlantYear(crop.getPlantDate() != null ? crop.getPlantDate().getYear() : null);
        registration.setFieldId(field.id());
        registration.setFieldName(field.name());
        registration.setRevenue(crop.getRevenue());
        return registration;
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

    private static void apply(Crop crop,
                              com.farm.microservice.domain.CropType cropType,
                              java.time.LocalDate plantDate,
                              java.time.LocalDate collectDate,
                              String fieldId,
                              java.math.BigDecimal revenue) {
        crop.setCropType(cropType);
        crop.setPlantDate(plantDate);
        crop.setCollectDate(collectDate);
        crop.setFieldId(normalizeFieldId(fieldId));
        crop.setRevenue(revenue);
    }

    private static String normalizeFieldId(String fieldId) {
        return fieldId == null || fieldId.isBlank() ? null : fieldId;
    }
}


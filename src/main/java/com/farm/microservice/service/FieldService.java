package com.farm.microservice.service;

import com.farm.microservice.domain.CropFieldRegistration;
import com.farm.microservice.domain.Field;
import com.farm.microservice.dto.CreateFieldRequest;
import com.farm.microservice.dto.FieldResponse;
import com.farm.microservice.dto.UpdateFieldRequest;
import com.farm.microservice.exception.BadRequestException;
import com.farm.microservice.exception.NotFoundException;
import com.farm.microservice.mapper.FieldMapper;
import com.farm.microservice.repository.FieldRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FieldService {

    private final FieldRepository fieldRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public FieldService(FieldRepository fieldRepository, AuthenticatedUserService authenticatedUserService) {
        this.fieldRepository = fieldRepository;
        this.authenticatedUserService = authenticatedUserService;
    }

    public FieldResponse create(CreateFieldRequest request) {
        validateBoundary(request.boundaryCoordinates().size());
        Field field = FieldMapper.toEntity(request);
        field.setCreatedBy(authenticatedUserService.currentUsernameOrSystem());
        return FieldMapper.toResponse(fieldRepository.save(field));
    }

    public List<FieldResponse> getAll() {
        return fieldRepository.findAll().stream()
                .filter(this::canAccess)
                .map(FieldMapper::toResponse)
                .toList();
    }

    public FieldResponse getById(String id) {
        return FieldMapper.toResponse(loadById(id));
    }

    public FieldResponse update(String id, UpdateFieldRequest request) {
        validateBoundary(request.boundaryCoordinates().size());
        Field field = loadById(id);
        FieldMapper.updateEntity(field, request);
        return FieldMapper.toResponse(fieldRepository.save(field));
    }

    public void delete(String id) {
        Field field = loadById(id);
        fieldRepository.delete(field);
    }

    public FieldResponse addImage(String fieldId, String imageUrl) {
        Field field = loadById(fieldId);
        field.getImageUrls().add(imageUrl);
        return FieldMapper.toResponse(fieldRepository.save(field));
    }

    public void registerCropAssociation(CropFieldRegistration registration) {
        Field field = loadById(registration.getFieldId());
        upsertRegistration(field, registration);
        fieldRepository.save(field);
    }

    public boolean existsById(String fieldId) {
        return fieldRepository.findById(fieldId)
                .filter(this::canAccess)
                .isPresent();
    }

    private Field loadById(String id) {
        Field field = fieldRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Field not found: " + id));

        if (!canAccess(field)) {
            throw new NotFoundException("Field not found: " + id);
        }

        return field;
    }

    private void validateBoundary(int boundarySize) {
        if (boundarySize < 3) {
            throw new BadRequestException("A field boundary must contain at least 3 coordinate points");
        }
    }

    private void upsertRegistration(Field field, CropFieldRegistration registration) {
        if (field.getCropRegistrations() == null) {
            field.setCropRegistrations(new java.util.ArrayList<>());
        }
        field.getCropRegistrations().removeIf(existing -> sameKey(existing, registration));
        field.getCropRegistrations().add(registration);
    }

    private boolean sameKey(CropFieldRegistration left, CropFieldRegistration right) {
        return equalsNullable(left.getCropId(), right.getCropId()) && equalsNullable(left.getPlantYear(), right.getPlantYear());
    }

    private boolean equalsNullable(Object left, Object right) {
        return left == null ? right == null : left.equals(right);
    }

    private boolean canAccess(Field field) {
        return authenticatedUserService.canAccess(field.getCreatedBy());
    }
}


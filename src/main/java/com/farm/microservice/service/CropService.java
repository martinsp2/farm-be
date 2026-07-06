package com.farm.microservice.service;

import com.farm.microservice.domain.Crop;
import com.farm.microservice.domain.CropFieldRegistration;
import com.farm.microservice.dto.CreateCropRequest;
import com.farm.microservice.dto.CropResponse;
import com.farm.microservice.dto.FieldResponse;
import com.farm.microservice.dto.UpdateCropRequest;
import com.farm.microservice.exception.BadRequestException;
import com.farm.microservice.exception.NotFoundException;
import com.farm.microservice.mapper.CropMapper;
import com.farm.microservice.repository.CropRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;

@Service
public class CropService {

    private final CropRepository cropRepository;
    private final FieldService fieldService;
    private final AuthenticatedUserService authenticatedUserService;

    public CropService(CropRepository cropRepository,
                       FieldService fieldService,
                       AuthenticatedUserService authenticatedUserService) {
        this.cropRepository = cropRepository;
        this.fieldService = fieldService;
        this.authenticatedUserService = authenticatedUserService;
    }

    public CropResponse create(CreateCropRequest request) {
        validateDates(request.plantDate(), request.collectDate());
        FieldResponse field = fieldService.getById(request.fieldId());
        Crop crop = CropMapper.toEntity(request);
        crop.setCreatedBy(authenticatedUserService.currentUsernameOrSystem());
        crop = cropRepository.save(crop);
        syncRegistrations(crop, field);
        return CropMapper.toResponse(cropRepository.save(crop), field);
    }

    public List<CropResponse> getAll() {
        return cropRepository.findAll().stream()
                .filter(this::canAccess)
                .map(crop -> CropMapper.toResponse(crop, resolveField(crop.getFieldId())))
                .toList();
    }

    public CropResponse getById(String id) {
        Crop crop = loadById(id);
        return CropMapper.toResponse(crop, resolveField(crop.getFieldId()));
    }

    public CropResponse update(String id, UpdateCropRequest request) {
        validateDates(request.plantDate(), request.collectDate());
        Crop crop = loadById(id);
        CropMapper.updateEntity(crop, request);
        FieldResponse field = fieldService.getById(crop.getFieldId());
        syncRegistrations(crop, field);
        return CropMapper.toResponse(cropRepository.save(crop), field);
    }

    public void delete(String id) {
        Crop crop = loadById(id);
        cropRepository.delete(crop);
    }

    private void syncRegistrations(Crop crop, FieldResponse field) {
        CropFieldRegistration registration = CropMapper.toRegistration(crop, field);
        fieldService.registerCropAssociation(registration);
        upsertRegistration(crop, registration);
    }

    private void upsertRegistration(Crop crop, CropFieldRegistration registration) {
        if (crop.getFieldRegistrations() == null) {
            crop.setFieldRegistrations(new ArrayList<>());
        }
        crop.getFieldRegistrations().removeIf(existing -> sameKey(existing, registration));
        crop.getFieldRegistrations().add(registration);
    }

    private boolean sameKey(CropFieldRegistration left, CropFieldRegistration right) {
        return equalsNullable(left.getFieldId(), right.getFieldId()) && equalsNullable(left.getPlantYear(), right.getPlantYear());
    }

    private FieldResponse resolveField(String fieldId) {
        return fieldId == null ? null : fieldService.getById(fieldId);
    }

    private Crop loadById(String id) {
        Crop crop = cropRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Crop not found: " + id));

        if (!canAccess(crop)) {
            throw new NotFoundException("Crop not found: " + id);
        }

        return crop;
    }

    private boolean equalsNullable(Object left, Object right) {
        return left == null ? right == null : left.equals(right);
    }

    private void validateDates(java.time.LocalDate plantDate, java.time.LocalDate collectDate) {
        if (collectDate != null && collectDate.isBefore(plantDate)) {
            throw new BadRequestException("collectDate cannot be before plantDate");
        }
    }

    private boolean canAccess(Crop crop) {
        return authenticatedUserService.canAccess(crop.getCreatedBy());
    }
}


package com.farm.microservice.service;

import com.farm.microservice.domain.Cattle;
import com.farm.microservice.domain.CattleFieldMovement;
import com.farm.microservice.dto.CattleResponse;
import com.farm.microservice.dto.CreateCattleRequest;
import com.farm.microservice.dto.FieldResponse;
import com.farm.microservice.dto.MoveCattleRequest;
import com.farm.microservice.dto.UpdateCattleRequest;
import com.farm.microservice.exception.BadRequestException;
import com.farm.microservice.exception.NotFoundException;
import com.farm.microservice.mapper.CattleMapper;
import com.farm.microservice.repository.CattleRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class CattleService {

    private final CattleRepository cattleRepository;
    private final FieldService fieldService;
    private final AuthenticatedUserService authenticatedUserService;

    public CattleService(CattleRepository cattleRepository,
                         FieldService fieldService,
                         AuthenticatedUserService authenticatedUserService) {
        this.cattleRepository = cattleRepository;
        this.fieldService = fieldService;
        this.authenticatedUserService = authenticatedUserService;
    }

    public CattleResponse create(CreateCattleRequest request) {
        String targetFieldId = normalizeFieldId(request.fieldId());
        validateFieldReference(targetFieldId);
        Cattle cattle = CattleMapper.toEntity(request);
        cattle.setCreatedBy(authenticatedUserService.currentUsernameOrSystem());
        if (hasText(targetFieldId)) {
            appendMovement(cattle, null, targetFieldId);
        }
        return saveAndMap(cattle);
    }

    public List<CattleResponse> getAll() {
        return cattleRepository.findAll().stream()
                .filter(this::canAccess)
                .map(CattleMapper::toResponse)
                .toList();
    }

    public CattleResponse getById(String id) {
        return CattleMapper.toResponse(loadById(id));
    }

    public CattleResponse update(String id, UpdateCattleRequest request) {
        String targetFieldId = normalizeFieldId(request.fieldId());
        validateFieldReference(targetFieldId);
        Cattle cattle = loadById(id);
        String previousFieldId = cattle.getFieldId();
        CattleMapper.updateEntity(cattle, request);
        if (!equalsNullable(previousFieldId, targetFieldId)) {
            appendMovement(cattle, previousFieldId, targetFieldId);
        }
        return saveAndMap(cattle);
    }

    public CattleResponse moveToField(String id, MoveCattleRequest request) {
        String targetFieldId = normalizeFieldId(request.targetFieldId());
        validateFieldReference(targetFieldId);

        Cattle cattle = loadById(id);
        String currentFieldId = cattle.getFieldId();
        if (equalsNullable(currentFieldId, targetFieldId)) {
            return CattleMapper.toResponse(cattle);
        }

        appendMovement(cattle, currentFieldId, targetFieldId);
        cattle.setFieldId(targetFieldId);
        return saveAndMap(cattle);
    }

    public void delete(String id) {
        Cattle cattle = loadById(id);
        cattleRepository.delete(cattle);
    }

    public CattleResponse addImage(String cattleId, String imageUrl) {
        Cattle cattle = loadById(cattleId);
        cattle.getImageUrls().add(imageUrl);
        return saveAndMap(cattle);
    }

    private CattleResponse saveAndMap(Cattle cattle) {
        try {
            return CattleMapper.toResponse(cattleRepository.save(cattle));
        } catch (DuplicateKeyException ex) {
            throw new BadRequestException("tagNumber must be unique");
        }
    }

    private void appendMovement(Cattle cattle, String fromFieldId, String toFieldId) {
        FieldSnapshot fromSnapshot = snapshotField(fromFieldId);
        FieldSnapshot toSnapshot = snapshotField(toFieldId);

        cattle.getFieldMovements().add(new CattleFieldMovement(
                Instant.now(),
                fromSnapshot.id(),
                fromSnapshot.name(),
                toSnapshot.id(),
                toSnapshot.name()
        ));
    }

    private FieldSnapshot snapshotField(String fieldId) {
        if (!hasText(fieldId)) {
            return new FieldSnapshot(null, null);
        }

        FieldResponse field = fieldService.getById(fieldId);
        return new FieldSnapshot(field.id(), field.name());
    }

    private Cattle loadById(String id) {
        Cattle cattle = cattleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cattle not found: " + id));

        if (!canAccess(cattle)) {
            throw new NotFoundException("Cattle not found: " + id);
        }

        return cattle;
    }

    private void validateFieldReference(String fieldId) {
        if (fieldId != null && !fieldId.isBlank() && !fieldService.existsById(fieldId)) {
            throw new BadRequestException("fieldId does not exist: " + fieldId);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String normalizeFieldId(String fieldId) {
        return hasText(fieldId) ? fieldId : null;
    }

    private boolean equalsNullable(String left, String right) {
        return left == null ? right == null : left.equals(right);
    }

    private boolean canAccess(Cattle cattle) {
        return authenticatedUserService.canAccess(cattle.getCreatedBy());
    }

    private record FieldSnapshot(String id, String name) {
    }
}


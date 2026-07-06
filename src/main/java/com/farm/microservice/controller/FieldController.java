package com.farm.microservice.controller;

import com.farm.microservice.dto.CreateFieldRequest;
import com.farm.microservice.dto.FieldResponse;
import com.farm.microservice.dto.ImageUploadResponse;
import com.farm.microservice.dto.UpdateFieldRequest;
import com.farm.microservice.service.FieldService;
import com.farm.microservice.service.MediaStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/fields")
@Tag(name = "Fields", description = "Field management endpoints")
public class FieldController {

    private final FieldService fieldService;
    private final MediaStorageService mediaStorageService;

    public FieldController(FieldService fieldService, MediaStorageService mediaStorageService) {
        this.fieldService = fieldService;
        this.mediaStorageService = mediaStorageService;
    }

    @PostMapping
    @Operation(summary = "Create field")
    public ResponseEntity<FieldResponse> create(@Valid @RequestBody CreateFieldRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fieldService.create(request));
    }

    @GetMapping
    @Operation(summary = "List fields")
    public List<FieldResponse> getAll() {
        return fieldService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get field by id")
    public FieldResponse getById(@PathVariable String id) {
        return fieldService.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update field")
    public FieldResponse update(@PathVariable String id, @Valid @RequestBody UpdateFieldRequest request) {
        return fieldService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete field")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        fieldService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/images")
    @Operation(summary = "Upload field image")
    public ResponseEntity<ImageUploadResponse> uploadImage(@PathVariable String id, @RequestParam("file") MultipartFile file) {
        String filename = mediaStorageService.store(file);
        String publicUrl = mediaStorageService.buildPublicUrl(filename);
        fieldService.addImage(id, publicUrl);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ImageUploadResponse(publicUrl));
    }
}


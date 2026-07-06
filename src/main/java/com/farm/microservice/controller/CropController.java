package com.farm.microservice.controller;

import com.farm.microservice.dto.CreateCropRequest;
import com.farm.microservice.dto.CropResponse;
import com.farm.microservice.dto.UpdateCropRequest;
import com.farm.microservice.service.CropService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/crops")
@Tag(name = "Crops", description = "Crop management endpoints")
public class CropController {

    private final CropService cropService;

    public CropController(CropService cropService) {
        this.cropService = cropService;
    }

    @PostMapping
    @Operation(summary = "Create crop")
    public ResponseEntity<CropResponse> create(@Valid @RequestBody CreateCropRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cropService.create(request));
    }

    @GetMapping
    @Operation(summary = "List crops")
    public List<CropResponse> getAll() {
        return cropService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get crop by id")
    public CropResponse getById(@PathVariable String id) {
        return cropService.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update crop")
    public CropResponse update(@PathVariable String id, @Valid @RequestBody UpdateCropRequest request) {
        return cropService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete crop")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        cropService.delete(id);
        return ResponseEntity.noContent().build();
    }
}


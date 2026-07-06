package com.farm.microservice.controller;

import com.farm.microservice.dto.CattleResponse;
import com.farm.microservice.dto.CreateCattleRequest;
import com.farm.microservice.dto.ImageUploadResponse;
import com.farm.microservice.dto.MoveCattleRequest;
import com.farm.microservice.dto.UpdateCattleRequest;
import com.farm.microservice.service.CattleService;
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
@RequestMapping("/api/v1/cattle")
@Tag(name = "Cattle", description = "Cattle management endpoints")
public class CattleController {

    private final CattleService cattleService;
    private final MediaStorageService mediaStorageService;

    public CattleController(CattleService cattleService, MediaStorageService mediaStorageService) {
        this.cattleService = cattleService;
        this.mediaStorageService = mediaStorageService;
    }

    @PostMapping
    @Operation(summary = "Create cattle")
    public ResponseEntity<CattleResponse> create(@Valid @RequestBody CreateCattleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cattleService.create(request));
    }

    @GetMapping
    @Operation(summary = "List cattle")
    public List<CattleResponse> getAll() {
        return cattleService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get cattle by id")
    public CattleResponse getById(@PathVariable String id) {
        return cattleService.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update cattle")
    public CattleResponse update(@PathVariable String id, @Valid @RequestBody UpdateCattleRequest request) {
        return cattleService.update(id, request);
    }

    @PostMapping("/{id}/move")
    @Operation(summary = "Move cattle to field")
    public CattleResponse move(@PathVariable String id, @Valid @RequestBody MoveCattleRequest request) {
        return cattleService.moveToField(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete cattle")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        cattleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/images")
    @Operation(summary = "Upload cattle image")
    public ResponseEntity<ImageUploadResponse> uploadImage(@PathVariable String id, @RequestParam("file") MultipartFile file) {
        String filename = mediaStorageService.store(file);
        String publicUrl = mediaStorageService.buildPublicUrl(filename);
        cattleService.addImage(id, publicUrl);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ImageUploadResponse(publicUrl));
    }
}


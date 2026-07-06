package com.farm.microservice.service;

import com.farm.microservice.exception.BadRequestException;
import com.farm.microservice.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class MediaStorageService {

    private final Path storageDirectory;

    public MediaStorageService(@Value("${app.media.base-dir:uploads}") String baseDir) {
        this.storageDirectory = Paths.get(baseDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.storageDirectory);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize uploads directory", ex);
        }
    }

    public String store(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File must not be empty");
        }

        String extension = resolveExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + extension;

        try {
            Path target = storageDirectory.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return filename;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store file", ex);
        }
    }

    public Resource loadAsResource(String filename) {
        try {
            Path filePath = storageDirectory.resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new NotFoundException("Media file not found: " + filename);
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new NotFoundException("Media file not found: " + filename);
        }
    }

    public String buildPublicUrl(String filename) {
        return "/api/v1/media/" + filename;
    }

    public Path resolvePath(String filename) {
        return storageDirectory.resolve(filename).normalize();
    }

    private String resolveExtension(String originalName) {
        if (originalName == null || !originalName.contains(".")) {
            return "";
        }
        return originalName.substring(originalName.lastIndexOf('.'));
    }
}


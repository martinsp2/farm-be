package com.farm.microservice.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "cattle")
public class Cattle {

    @Id
    private String id;

    @Indexed(unique = true)
    private String tagNumber;

    private String name;
    private String createdBy;
    private String breed;
    private LocalDate birthDate;
    private String fieldId;
    private GeoPoint lastKnownLocation;
    private List<String> imageUrls = new ArrayList<>();
    private List<CattleFieldMovement> fieldMovements = new ArrayList<>();

    public Cattle() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTagNumber() {
        return tagNumber;
    }

    public void setTagNumber(String tagNumber) {
        this.tagNumber = tagNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getFieldId() {
        return fieldId;
    }

    public void setFieldId(String fieldId) {
        this.fieldId = fieldId;
    }

    public GeoPoint getLastKnownLocation() {
        return lastKnownLocation;
    }

    public void setLastKnownLocation(GeoPoint lastKnownLocation) {
        this.lastKnownLocation = lastKnownLocation;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public List<CattleFieldMovement> getFieldMovements() {
        return fieldMovements;
    }

    public void setFieldMovements(List<CattleFieldMovement> fieldMovements) {
        this.fieldMovements = fieldMovements;
    }
}


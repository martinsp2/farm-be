package com.farm.microservice.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "fields")
public class Field {

    @Id
    private String id;
    private String name;
    private String createdBy;
    private String description;
    private BigDecimal areaHectares;
    private GeoPoint centerLocation;
    private List<GeoPoint> boundaryCoordinates = new ArrayList<>();
    private List<String> imageUrls = new ArrayList<>();
    private List<CropFieldRegistration> cropRegistrations = new ArrayList<>();

    public Field() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAreaHectares() {
        return areaHectares;
    }

    public void setAreaHectares(BigDecimal areaHectares) {
        this.areaHectares = areaHectares;
    }

    public GeoPoint getCenterLocation() {
        return centerLocation;
    }

    public void setCenterLocation(GeoPoint centerLocation) {
        this.centerLocation = centerLocation;
    }

    public List<GeoPoint> getBoundaryCoordinates() {
        return boundaryCoordinates;
    }

    public void setBoundaryCoordinates(List<GeoPoint> boundaryCoordinates) {
        this.boundaryCoordinates = boundaryCoordinates;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public List<CropFieldRegistration> getCropRegistrations() {
        return cropRegistrations;
    }

    public void setCropRegistrations(List<CropFieldRegistration> cropRegistrations) {
        this.cropRegistrations = cropRegistrations;
    }
}


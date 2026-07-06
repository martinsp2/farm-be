package com.farm.microservice.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class CropFieldRegistration {

    private Instant registeredAt;
    private String cropId;
    private CropType cropType;
    private LocalDate plantDate;
    private LocalDate collectDate;
    private Integer plantYear;
    private String fieldId;
    private String fieldName;
    private BigDecimal revenue;

    public CropFieldRegistration() {
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(Instant registeredAt) {
        this.registeredAt = registeredAt;
    }

    public String getCropId() {
        return cropId;
    }

    public void setCropId(String cropId) {
        this.cropId = cropId;
    }

    public CropType getCropType() {
        return cropType;
    }

    public void setCropType(CropType cropType) {
        this.cropType = cropType;
    }

    public LocalDate getPlantDate() {
        return plantDate;
    }

    public void setPlantDate(LocalDate plantDate) {
        this.plantDate = plantDate;
    }

    public LocalDate getCollectDate() {
        return collectDate;
    }

    public void setCollectDate(LocalDate collectDate) {
        this.collectDate = collectDate;
    }

    public Integer getPlantYear() {
        return plantYear;
    }

    public void setPlantYear(Integer plantYear) {
        this.plantYear = plantYear;
    }

    public String getFieldId() {
        return fieldId;
    }

    public void setFieldId(String fieldId) {
        this.fieldId = fieldId;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }
}


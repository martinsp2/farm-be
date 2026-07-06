package com.farm.microservice.domain;

import java.time.Instant;

public class CattleFieldMovement {

    private Instant movedAt;
    private String fromFieldId;
    private String fromFieldName;
    private String toFieldId;
    private String toFieldName;

    public CattleFieldMovement() {
    }

    public CattleFieldMovement(Instant movedAt, String fromFieldId, String fromFieldName, String toFieldId, String toFieldName) {
        this.movedAt = movedAt;
        this.fromFieldId = fromFieldId;
        this.fromFieldName = fromFieldName;
        this.toFieldId = toFieldId;
        this.toFieldName = toFieldName;
    }

    public Instant getMovedAt() {
        return movedAt;
    }

    public void setMovedAt(Instant movedAt) {
        this.movedAt = movedAt;
    }

    public String getFromFieldId() {
        return fromFieldId;
    }

    public void setFromFieldId(String fromFieldId) {
        this.fromFieldId = fromFieldId;
    }

    public String getFromFieldName() {
        return fromFieldName;
    }

    public void setFromFieldName(String fromFieldName) {
        this.fromFieldName = fromFieldName;
    }

    public String getToFieldId() {
        return toFieldId;
    }

    public void setToFieldId(String toFieldId) {
        this.toFieldId = toFieldId;
    }

    public String getToFieldName() {
        return toFieldName;
    }

    public void setToFieldName(String toFieldName) {
        this.toFieldName = toFieldName;
    }
}


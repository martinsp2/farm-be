package com.farm.microservice.dto;

import java.time.Instant;

public record CattleMovementResponse(
        Instant movedAt,
        String fromFieldId,
        String fromFieldName,
        String toFieldId,
        String toFieldName
) {
}


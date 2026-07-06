package com.farm.microservice.dto;

import jakarta.validation.constraints.NotBlank;

public record MoveCattleRequest(
        @NotBlank String targetFieldId
) {
}


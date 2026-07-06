package com.farm.microservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RegisterRequest(
        @NotBlank String username,
        @NotBlank @Size(min = 8, max = 128) String password,
        List<String> roles
) {
}


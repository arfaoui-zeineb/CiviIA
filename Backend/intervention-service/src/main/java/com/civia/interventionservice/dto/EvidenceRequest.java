package com.civia.interventionservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EvidenceRequest(
        @NotBlank @Size(max = 2048) String imageUrl,
        @Size(max = 1000) String description
) {
}

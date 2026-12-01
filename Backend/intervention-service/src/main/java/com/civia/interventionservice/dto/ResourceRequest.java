package com.civia.interventionservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ResourceRequest(
        @NotNull @Positive Long resourceId,
        @NotNull @Positive Integer quantity
) {
}

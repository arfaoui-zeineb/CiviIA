package com.civia.interventionservice.dto;

import com.civia.interventionservice.domain.InterventionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record InterventionRequest(
        @NotNull @Positive Long incidentId,
        @NotNull @Positive Long departmentId,
        @NotBlank @Size(max = 150) String title,
        @Size(max = 2000) String description,
        @NotNull LocalDateTime plannedAt,
        InterventionStatus status
) {
}

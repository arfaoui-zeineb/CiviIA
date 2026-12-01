package com.civia.infrastructureservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

public record MaintenanceRequest(
        @NotNull LocalDate date,
        @NotBlank String description,
        @PositiveOrZero Double cost,
        String interventionId) {
}
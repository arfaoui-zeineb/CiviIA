package com.civia.infrastructureservice.dto;

import com.civia.infrastructureservice.model.EquipmentStatus;
import com.civia.infrastructureservice.model.EquipmentType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EquipmentRequest(
        @NotBlank String reference,
        @NotNull EquipmentType type,
        @NotBlank String zone,
        @DecimalMin("-90") @DecimalMax("90") double latitude,
        @DecimalMin("-180") @DecimalMax("180") double longitude,
        EquipmentStatus status,
        LocalDate installationDate) {
}
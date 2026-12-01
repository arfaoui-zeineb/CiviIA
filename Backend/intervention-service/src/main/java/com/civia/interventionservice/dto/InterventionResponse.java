package com.civia.interventionservice.dto;

import com.civia.interventionservice.domain.InterventionStatus;

import java.time.LocalDateTime;

public record InterventionResponse(
        Long id,
        Long incidentId,
        Long departmentId,
        String title,
        String description,
        InterventionStatus status,
        LocalDateTime plannedAt,
        LocalDateTime closedAt
) {
}

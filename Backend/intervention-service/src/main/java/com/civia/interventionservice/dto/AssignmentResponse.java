package com.civia.interventionservice.dto;

public record AssignmentResponse(
        Long id,
        Long interventionId,
        Long employeeId,
        String role
) {
}

package com.civia.interventionservice.dto;

public record ResourceResponse(
        Long id,
        Long interventionId,
        Long resourceId,
        Integer quantity
) {
}

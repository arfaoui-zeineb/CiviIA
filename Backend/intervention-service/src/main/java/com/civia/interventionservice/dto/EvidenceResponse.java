package com.civia.interventionservice.dto;

import java.time.LocalDateTime;

public record EvidenceResponse(
        Long id,
        Long interventionId,
        String imageUrl,
        String description,
        LocalDateTime createdAt
) {
}

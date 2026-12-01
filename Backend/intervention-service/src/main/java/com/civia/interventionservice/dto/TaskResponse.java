package com.civia.interventionservice.dto;

import com.civia.interventionservice.domain.TaskStatus;

import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        Long interventionId,
        String description,
        TaskStatus status,
        LocalDateTime dueDate
) {
}

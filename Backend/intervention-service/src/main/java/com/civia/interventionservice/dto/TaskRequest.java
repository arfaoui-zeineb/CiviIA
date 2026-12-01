package com.civia.interventionservice.dto;

import com.civia.interventionservice.domain.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record TaskRequest(
        @NotBlank @Size(max = 1000) String description,
        TaskStatus status,
        LocalDateTime dueDate
) {
}

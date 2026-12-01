package com.civia.infrastructureservice.dto;

import com.civia.infrastructureservice.model.MaintenanceRecord;

import java.time.LocalDate;

public record MaintenanceResponse(
        String id,
        String equipmentId,
        String interventionId,
        LocalDate date,
        String description,
        Double cost) {

    public static MaintenanceResponse from(MaintenanceRecord m) {
        return new MaintenanceResponse(m.getId(), m.getEquipmentId(), m.getInterventionId(),
                m.getDate(), m.getDescription(), m.getCost());
    }
}
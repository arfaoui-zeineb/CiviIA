package com.civia.infrastructureservice.dto;

import com.civia.infrastructureservice.model.Equipment;
import com.civia.infrastructureservice.model.EquipmentStatus;
import com.civia.infrastructureservice.model.EquipmentType;

import java.time.LocalDate;

public record EquipmentResponse(
        String id,
        String reference,
        EquipmentType type,
        String zone,
        double latitude,
        double longitude,
        EquipmentStatus status,
        LocalDate installationDate) {

    public static EquipmentResponse from(Equipment e) {
        return new EquipmentResponse(e.getId(), e.getReference(), e.getType(), e.getZone(),
                e.getLatitude(), e.getLongitude(), e.getStatus(), e.getInstallationDate());
    }
}
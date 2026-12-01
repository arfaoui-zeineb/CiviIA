package com.civia.infrastructureservice.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document("equipments")
@Getter
@Setter
@NoArgsConstructor
public class Equipment {

    @Id
    private String id;

    @Indexed(unique = true)
    private String reference;

    private EquipmentType type;
    private String zone;
    private double latitude;
    private double longitude;
    private EquipmentStatus status;
    private LocalDate installationDate;
}
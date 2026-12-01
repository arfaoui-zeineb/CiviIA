package com.civia.interventionservice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "intervention_assignments",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_assignment_intervention_employee",
                columnNames = {"intervention_id", "employee_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class InterventionAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "intervention_id", nullable = false)
    private Long interventionId;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(nullable = false, length = 100)
    private String role;
}

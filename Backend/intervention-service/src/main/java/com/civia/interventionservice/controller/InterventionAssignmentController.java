package com.civia.interventionservice.controller;

import com.civia.interventionservice.dto.AssignmentRequest;
import com.civia.interventionservice.dto.AssignmentResponse;
import com.civia.interventionservice.service.InterventionAssignmentService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Affectations", description = "Gestion des employés affectés aux interventions")
public class InterventionAssignmentController {
    private final InterventionAssignmentService service;

    public InterventionAssignmentController(InterventionAssignmentService service) {
        this.service = service;
    }

    @GetMapping({"/api/interventions/{interventionId}/assignments",
            "/api/intervention/api/interventions/{interventionId}/assignments"})
    @Operation(summary = "Lister les affectations d'une intervention")
    public List<AssignmentResponse> findAll(@PathVariable Long interventionId) {
        return service.findAll(interventionId);
    }

    @PostMapping({"/api/interventions/{interventionId}/assignments",
            "/api/intervention/api/interventions/{interventionId}/assignments"})
    @Operation(summary = "Affecter un employé à une intervention")
    public ResponseEntity<AssignmentResponse> create(
            @PathVariable Long interventionId,
            @Valid @RequestBody AssignmentRequest request
    ) {
        return ResponseEntity.status(201).body(service.create(interventionId, request));
    }

    @PutMapping({"/api/intervention-assignments/{id}", "/api/intervention/api/intervention-assignments/{id}"})
    @Operation(summary = "Mettre à jour une affectation")
    public AssignmentResponse update(@PathVariable Long id, @Valid @RequestBody AssignmentRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping({"/api/intervention-assignments/{id}", "/api/intervention/api/intervention-assignments/{id}"})
    @Operation(summary = "Retirer une affectation")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

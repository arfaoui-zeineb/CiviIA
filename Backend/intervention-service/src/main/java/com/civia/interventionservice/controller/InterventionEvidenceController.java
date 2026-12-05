package com.civia.interventionservice.controller;

import com.civia.interventionservice.dto.EvidenceRequest;
import com.civia.interventionservice.dto.EvidenceResponse;
import com.civia.interventionservice.service.InterventionEvidenceService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Preuves", description = "Gestion des preuves associées aux interventions")
public class InterventionEvidenceController {
    private final InterventionEvidenceService service;

    public InterventionEvidenceController(InterventionEvidenceService service) {
        this.service = service;
    }

    @GetMapping({"/api/interventions/{interventionId}/evidence",
            "/api/intervention/api/interventions/{interventionId}/evidence"})
    @Operation(summary = "Lister les preuves d'une intervention")
    public List<EvidenceResponse> findAll(@PathVariable Long interventionId) {
        return service.findAll(interventionId);
    }

    @PostMapping({"/api/interventions/{interventionId}/evidence",
            "/api/intervention/api/interventions/{interventionId}/evidence"})
    @Operation(summary = "Ajouter une preuve à une intervention")
    public ResponseEntity<EvidenceResponse> create(
            @PathVariable Long interventionId,
            @Valid @RequestBody EvidenceRequest request
    ) {
        return ResponseEntity.status(201).body(service.create(interventionId, request));
    }

    @DeleteMapping({"/api/intervention-evidence/{id}", "/api/intervention/api/intervention-evidence/{id}"})
    @Operation(summary = "Supprimer une preuve")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

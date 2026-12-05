package com.civia.interventionservice.controller;

import com.civia.interventionservice.dto.ResourceRequest;
import com.civia.interventionservice.dto.ResourceResponse;
import com.civia.interventionservice.service.InterventionResourceService;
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
@Tag(name = "Ressources", description = "Gestion des ressources utilisées par les interventions")
public class InterventionResourceController {
    private final InterventionResourceService service;

    public InterventionResourceController(InterventionResourceService service) {
        this.service = service;
    }

    @GetMapping({"/api/interventions/{interventionId}/resources",
            "/api/intervention/api/interventions/{interventionId}/resources"})
    @Operation(summary = "Lister les ressources d'une intervention")
    public List<ResourceResponse> findAll(@PathVariable Long interventionId) {
        return service.findAll(interventionId);
    }

    @PostMapping({"/api/interventions/{interventionId}/resources",
            "/api/intervention/api/interventions/{interventionId}/resources"})
    @Operation(summary = "Ajouter une ressource à une intervention")
    public ResponseEntity<ResourceResponse> create(
            @PathVariable Long interventionId,
            @Valid @RequestBody ResourceRequest request
    ) {
        return ResponseEntity.status(201).body(service.create(interventionId, request));
    }

    @PutMapping({"/api/intervention-resources/{id}", "/api/intervention/api/intervention-resources/{id}"})
    @Operation(summary = "Mettre à jour une ressource liée")
    public ResourceResponse update(@PathVariable Long id, @Valid @RequestBody ResourceRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping({"/api/intervention-resources/{id}", "/api/intervention/api/intervention-resources/{id}"})
    @Operation(summary = "Retirer une ressource d'une intervention")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

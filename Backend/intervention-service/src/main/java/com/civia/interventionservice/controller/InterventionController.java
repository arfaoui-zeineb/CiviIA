package com.civia.interventionservice.controller;

import com.civia.interventionservice.dto.InterventionRequest;
import com.civia.interventionservice.dto.InterventionResponse;
import com.civia.interventionservice.service.InterventionService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping({"/api/interventions", "/api/intervention/api/interventions"})
@Tag(name = "Interventions", description = "Création, consultation, mise à jour et annulation des interventions")
public class InterventionController {
    private final InterventionService service;

    public InterventionController(InterventionService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les interventions")
    public List<InterventionResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une intervention")
    public InterventionResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @Operation(summary = "Créer une intervention")
    public ResponseEntity<InterventionResponse> create(@Valid @RequestBody InterventionRequest request) {
        InterventionResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/interventions/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une intervention")
    public InterventionResponse update(
            @PathVariable Long id,
            @Valid @RequestBody InterventionRequest request
    ) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Annuler une intervention")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        service.cancel(id);
        return ResponseEntity.noContent().build();
    }
}

package com.civia.interventionservice.controller;

import com.civia.interventionservice.dto.TaskRequest;
import com.civia.interventionservice.dto.TaskResponse;
import com.civia.interventionservice.service.InterventionTaskService;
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

import java.util.List;

@RestController
@Tag(name = "Tâches", description = "Gestion des tâches liées aux interventions")
public class InterventionTaskController {
    private final InterventionTaskService service;

    public InterventionTaskController(InterventionTaskService service) {
        this.service = service;
    }

    @GetMapping({"/api/interventions/{interventionId}/tasks",
            "/api/intervention/api/interventions/{interventionId}/tasks"})
    @Operation(summary = "Lister les tâches d'une intervention")
    public List<TaskResponse> findAll(@PathVariable Long interventionId) {
        return service.findAll(interventionId);
    }

    @PostMapping({"/api/interventions/{interventionId}/tasks",
            "/api/intervention/api/interventions/{interventionId}/tasks"})
    @Operation(summary = "Ajouter une tâche à une intervention")
    public ResponseEntity<TaskResponse> create(
            @PathVariable Long interventionId,
            @Valid @RequestBody TaskRequest request
    ) {
        return ResponseEntity.status(201).body(service.create(interventionId, request));
    }

    @PutMapping({"/api/intervention-tasks/{id}", "/api/intervention/api/intervention-tasks/{id}"})
    @Operation(summary = "Mettre à jour une tâche")
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping({"/api/intervention-tasks/{id}", "/api/intervention/api/intervention-tasks/{id}"})
    @Operation(summary = "Supprimer une tâche")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

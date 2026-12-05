package com.civia.infrastructureservice.controller;

import com.civia.infrastructureservice.dto.MaintenanceRequest;
import com.civia.infrastructureservice.dto.MaintenanceResponse;
import com.civia.infrastructureservice.service.MaintenanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceService service;

    @GetMapping({"/api/equipments/{id}/maintenance-records",
            "/api/infrastructure/api/equipments/{id}/maintenance-records"})
    public Page<MaintenanceResponse> list(@PathVariable String id, Pageable pageable) {
        return service.list(id, pageable);
    }

    @PostMapping({"/api/equipments/{id}/maintenance-records",
            "/api/infrastructure/api/equipments/{id}/maintenance-records"})
    public ResponseEntity<MaintenanceResponse> add(@PathVariable String id,
                                                   @Valid @RequestBody MaintenanceRequest request) {
        MaintenanceResponse created = service.add(id, request);
        URI location = URI.create("/api/maintenance-records/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping({"/api/maintenance-records/{id}", "/api/infrastructure/api/maintenance-records/{id}"})
    public MaintenanceResponse get(@PathVariable String id) {
        return service.findById(id);
    }

    @PutMapping({"/api/maintenance-records/{id}", "/api/infrastructure/api/maintenance-records/{id}"})
    public MaintenanceResponse update(@PathVariable String id,
                                      @Valid @RequestBody MaintenanceRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping({"/api/maintenance-records/{id}", "/api/infrastructure/api/maintenance-records/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
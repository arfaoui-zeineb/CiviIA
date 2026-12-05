package com.civia.infrastructureservice.controller;

import com.civia.infrastructureservice.dto.EquipmentRequest;
import com.civia.infrastructureservice.dto.EquipmentResponse;
import com.civia.infrastructureservice.model.EquipmentStatus;
import com.civia.infrastructureservice.model.EquipmentType;
import com.civia.infrastructureservice.service.EquipmentService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping({"/api/equipments", "/api/infrastructure/api/equipments"})
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService service;

    @GetMapping
    public Page<EquipmentResponse> list(
            @RequestParam(required = false) String zone,
            @RequestParam(required = false) EquipmentType type,
            @RequestParam(required = false) EquipmentStatus status,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) Double radiusKm,
            Pageable pageable) {
        return service.findAll(zone, type, status, lat, lng, radiusKm, pageable);
    }

    @GetMapping("/{id}")
    public EquipmentResponse get(@PathVariable String id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<EquipmentResponse> create(@Valid @RequestBody EquipmentRequest request) {
        EquipmentResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public EquipmentResponse update(@PathVariable String id, @Valid @RequestBody EquipmentRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable String id) {
        service.deactivate(id);
    }
}
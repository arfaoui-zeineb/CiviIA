package com.civia.infrastructureservice.service;

import com.civia.infrastructureservice.dto.EquipmentRequest;
import com.civia.infrastructureservice.dto.EquipmentResponse;
import com.civia.infrastructureservice.exception.ConflictException;
import com.civia.infrastructureservice.exception.ResourceNotFoundException;
import com.civia.infrastructureservice.model.Equipment;
import com.civia.infrastructureservice.model.EquipmentStatus;
import com.civia.infrastructureservice.model.EquipmentType;
import com.civia.infrastructureservice.repository.EquipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentRepository repository;
    private final MongoTemplate mongoTemplate;

    public EquipmentResponse create(EquipmentRequest request) {
        if (repository.existsByReference(request.reference())) {
            throw new ConflictException("Référence déjà utilisée : " + request.reference());
        }
        Equipment equipment = new Equipment();
        apply(equipment, request);
        if (equipment.getStatus() == null) {
            equipment.setStatus(EquipmentStatus.IN_SERVICE);
        }
        return EquipmentResponse.from(repository.save(equipment));
    }

    public Page<EquipmentResponse> findAll(String zone, EquipmentType type, EquipmentStatus status,
                                           Double lat, Double lng, Double radiusKm, Pageable pageable) {
        Query query = new Query();
        if (zone != null) {
            query.addCriteria(Criteria.where("zone").is(zone));
        }
        if (type != null) {
            query.addCriteria(Criteria.where("type").is(type));
        }
        if (status != null) {
            query.addCriteria(Criteria.where("status").is(status));
        }
        if (lat != null && lng != null && radiusKm != null) {
            // Proximité GPS : carré approximatif autour du point (1 degré de latitude = 111 km)
            double deltaLat = radiusKm / 111.0;
            double deltaLng = radiusKm / (111.0 * Math.cos(Math.toRadians(lat)));
            query.addCriteria(Criteria.where("latitude").gte(lat - deltaLat).lte(lat + deltaLat));
            query.addCriteria(Criteria.where("longitude").gte(lng - deltaLng).lte(lng + deltaLng));
        }
        long total = mongoTemplate.count(query, Equipment.class);
        List<EquipmentResponse> items = mongoTemplate.find(query.with(pageable), Equipment.class)
                .stream()
                .map(EquipmentResponse::from)
                .toList();
        return new PageImpl<>(items, pageable, total);
    }

    public EquipmentResponse findById(String id) {
        return EquipmentResponse.from(get(id));
    }

    public EquipmentResponse update(String id, EquipmentRequest request) {
        Equipment equipment = get(id);
        if (!equipment.getReference().equals(request.reference())
                && repository.existsByReference(request.reference())) {
            throw new ConflictException("Référence déjà utilisée : " + request.reference());
        }
        apply(equipment, request);
        return EquipmentResponse.from(repository.save(equipment));
    }

    // DELETE = désactivation : l'équipement n'est jamais supprimé, son historique est conservé
    public void deactivate(String id) {
        Equipment equipment = get(id);
        equipment.setStatus(EquipmentStatus.DECOMMISSIONED);
        repository.save(equipment);
    }

    public boolean exists(String id) {
        return repository.existsById(id);
    }

    private Equipment get(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Équipement introuvable : " + id));
    }

    private void apply(Equipment equipment, EquipmentRequest request) {
        equipment.setReference(request.reference());
        equipment.setType(request.type());
        equipment.setZone(request.zone());
        equipment.setLatitude(request.latitude());
        equipment.setLongitude(request.longitude());
        if (request.status() != null) {
            equipment.setStatus(request.status());
        }
        equipment.setInstallationDate(request.installationDate());
    }
}
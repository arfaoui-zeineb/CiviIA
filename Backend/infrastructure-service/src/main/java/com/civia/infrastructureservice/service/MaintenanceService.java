
package com.civia.infrastructureservice.service;

import com.civia.infrastructureservice.dto.MaintenanceRequest;
import com.civia.infrastructureservice.dto.MaintenanceResponse;
import com.civia.infrastructureservice.exception.ResourceNotFoundException;
import com.civia.infrastructureservice.model.MaintenanceRecord;
import com.civia.infrastructureservice.repository.MaintenanceRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class MaintenanceService {

    private final MaintenanceRecordRepository repository;
    private final EquipmentService equipmentService;
    private final RestTemplate restTemplate;

    public MaintenanceResponse add(String equipmentId, MaintenanceRequest request) {
        checkEquipmentExists(equipmentId);
        checkInterventionExists(request.interventionId());

        MaintenanceRecord record = new MaintenanceRecord();
        record.setEquipmentId(equipmentId);
        apply(record, request);

        return MaintenanceResponse.from(repository.save(record));
    }

    public Page<MaintenanceResponse> list(String equipmentId, Pageable pageable) {
        checkEquipmentExists(equipmentId);
        return repository.findByEquipmentId(equipmentId, pageable)
                .map(MaintenanceResponse::from);
    }

    public MaintenanceResponse findById(String id) {
        return MaintenanceResponse.from(get(id));
    }

    public MaintenanceResponse update(String id, MaintenanceRequest request) {
        MaintenanceRecord record = get(id);
        checkInterventionExists(request.interventionId());
        apply(record, request);

        return MaintenanceResponse.from(repository.save(record));
    }

    public void delete(String id) {
        get(id);
        repository.deleteById(id);
    }

    private MaintenanceRecord get(String id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Maintenance introuvable : " + id));
    }

    private void checkEquipmentExists(String equipmentId) {
        if (!equipmentService.exists(equipmentId)) {
            throw new ResourceNotFoundException(
                    "Équipement introuvable : " + equipmentId);
        }
    }

    private void checkInterventionExists(String interventionId) {
        // Intervention is optional
        if (interventionId == null || interventionId.isBlank()) {
            return;
        }

        try {
            restTemplate.getForObject(
                    "http://intervention-service/api/interventions/{id}",
                    Object.class,
                    interventionId
            );
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException(
                    "Intervention introuvable : " + interventionId);
        } catch (RestClientException e) {
            throw new IllegalStateException(
                    "Impossible de contacter Intervention Service", e);
        }
    }

    private void apply(MaintenanceRecord record, MaintenanceRequest request) {
        record.setDate(request.date());
        record.setDescription(request.description());
        record.setCost(request.cost());
        record.setInterventionId(request.interventionId());
    }
}

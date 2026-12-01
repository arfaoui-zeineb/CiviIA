package com.civia.interventionservice.service;

import com.civia.interventionservice.domain.InterventionEvidence;
import com.civia.interventionservice.dto.EvidenceRequest;
import com.civia.interventionservice.dto.EvidenceResponse;
import com.civia.interventionservice.exception.ResourceNotFoundException;
import com.civia.interventionservice.repository.InterventionEvidenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class InterventionEvidenceService {
    private final InterventionEvidenceRepository repository;
    private final InterventionService interventionService;

    public InterventionEvidenceService(
            InterventionEvidenceRepository repository,
            InterventionService interventionService
    ) {
        this.repository = repository;
        this.interventionService = interventionService;
    }

    @Transactional(readOnly = true)
    public List<EvidenceResponse> findAll(Long interventionId) {
        interventionService.getRequired(interventionId);
        return repository.findAllByInterventionIdOrderByIdAsc(interventionId).stream()
                .map(this::toResponse).toList();
    }

    public EvidenceResponse create(Long interventionId, EvidenceRequest request) {
        interventionService.requireModifiable(interventionId);
        InterventionEvidence evidence = new InterventionEvidence();
        evidence.setInterventionId(interventionId);
        evidence.setImageUrl(request.imageUrl().trim());
        evidence.setDescription(request.description());
        evidence.setCreatedAt(LocalDateTime.now());
        return toResponse(repository.save(evidence));
    }

    public void delete(Long id) {
        InterventionEvidence evidence = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evidence " + id + " was not found"));
        interventionService.requireModifiable(evidence.getInterventionId());
        repository.delete(evidence);
    }

    private EvidenceResponse toResponse(InterventionEvidence evidence) {
        return new EvidenceResponse(evidence.getId(), evidence.getInterventionId(), evidence.getImageUrl(),
                evidence.getDescription(), evidence.getCreatedAt());
    }
}

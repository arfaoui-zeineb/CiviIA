package com.civia.interventionservice.service;

import com.civia.interventionservice.domain.InterventionResource;
import com.civia.interventionservice.dto.ResourceRequest;
import com.civia.interventionservice.dto.ResourceResponse;
import com.civia.interventionservice.exception.ConflictException;
import com.civia.interventionservice.exception.ResourceNotFoundException;
import com.civia.interventionservice.repository.InterventionResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InterventionResourceService {
    private final InterventionResourceRepository repository;
    private final InterventionService interventionService;

    public InterventionResourceService(
            InterventionResourceRepository repository,
            InterventionService interventionService
    ) {
        this.repository = repository;
        this.interventionService = interventionService;
    }

    @Transactional(readOnly = true)
    public List<ResourceResponse> findAll(Long interventionId) {
        interventionService.getRequired(interventionId);
        return repository.findAllByInterventionIdOrderByIdAsc(interventionId).stream()
                .map(this::toResponse).toList();
    }

    public ResourceResponse create(Long interventionId, ResourceRequest request) {
        interventionService.requireModifiable(interventionId);
        if (repository.existsByInterventionIdAndResourceId(interventionId, request.resourceId())) {
            throw new ConflictException("Resource is already attached to this intervention");
        }
        InterventionResource resource = new InterventionResource();
        resource.setInterventionId(interventionId);
        apply(resource, request);
        return toResponse(repository.save(resource));
    }

    public ResourceResponse update(Long id, ResourceRequest request) {
        InterventionResource resource = getRequired(id);
        interventionService.requireModifiable(resource.getInterventionId());
        if (repository.existsByInterventionIdAndResourceIdAndIdNot(
                resource.getInterventionId(), request.resourceId(), id)) {
            throw new ConflictException("Resource is already attached to this intervention");
        }
        apply(resource, request);
        return toResponse(repository.save(resource));
    }

    public void delete(Long id) {
        InterventionResource resource = getRequired(id);
        interventionService.requireModifiable(resource.getInterventionId());
        repository.delete(resource);
    }

    private InterventionResource getRequired(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource assignment " + id + " was not found"));
    }

    private void apply(InterventionResource resource, ResourceRequest request) {
        resource.setResourceId(request.resourceId());
        resource.setQuantity(request.quantity());
    }

    private ResourceResponse toResponse(InterventionResource resource) {
        return new ResourceResponse(resource.getId(), resource.getInterventionId(),
                resource.getResourceId(), resource.getQuantity());
    }
}

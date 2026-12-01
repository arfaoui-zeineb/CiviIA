package com.civia.interventionservice.service;

import com.civia.interventionservice.domain.InterventionAssignment;
import com.civia.interventionservice.dto.AssignmentRequest;
import com.civia.interventionservice.dto.AssignmentResponse;
import com.civia.interventionservice.exception.ConflictException;
import com.civia.interventionservice.exception.ResourceNotFoundException;
import com.civia.interventionservice.repository.InterventionAssignmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InterventionAssignmentService {
    private final InterventionAssignmentRepository repository;
    private final InterventionService interventionService;

    public InterventionAssignmentService(
            InterventionAssignmentRepository repository,
            InterventionService interventionService
    ) {
        this.repository = repository;
        this.interventionService = interventionService;
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> findAll(Long interventionId) {
        interventionService.getRequired(interventionId);
        return repository.findAllByInterventionIdOrderByIdAsc(interventionId).stream()
                .map(this::toResponse).toList();
    }

    public AssignmentResponse create(Long interventionId, AssignmentRequest request) {
        interventionService.requireModifiable(interventionId);
        if (repository.existsByInterventionIdAndEmployeeId(interventionId, request.employeeId())) {
            throw new ConflictException("Employee is already assigned to this intervention");
        }
        InterventionAssignment assignment = new InterventionAssignment();
        assignment.setInterventionId(interventionId);
        apply(assignment, request);
        return toResponse(repository.save(assignment));
    }

    public AssignmentResponse update(Long id, AssignmentRequest request) {
        InterventionAssignment assignment = getRequired(id);
        interventionService.requireModifiable(assignment.getInterventionId());
        if (repository.existsByInterventionIdAndEmployeeIdAndIdNot(
                assignment.getInterventionId(), request.employeeId(), id)) {
            throw new ConflictException("Employee is already assigned to this intervention");
        }
        apply(assignment, request);
        return toResponse(repository.save(assignment));
    }

    public void delete(Long id) {
        InterventionAssignment assignment = getRequired(id);
        interventionService.requireModifiable(assignment.getInterventionId());
        repository.delete(assignment);
    }

    private InterventionAssignment getRequired(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment " + id + " was not found"));
    }

    private void apply(InterventionAssignment assignment, AssignmentRequest request) {
        assignment.setEmployeeId(request.employeeId());
        assignment.setRole(request.role().trim());
    }

    private AssignmentResponse toResponse(InterventionAssignment assignment) {
        return new AssignmentResponse(assignment.getId(), assignment.getInterventionId(),
                assignment.getEmployeeId(), assignment.getRole());
    }
}

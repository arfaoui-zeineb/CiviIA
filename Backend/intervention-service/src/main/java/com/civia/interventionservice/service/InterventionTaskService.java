package com.civia.interventionservice.service;

import com.civia.interventionservice.domain.InterventionTask;
import com.civia.interventionservice.domain.TaskStatus;
import com.civia.interventionservice.dto.TaskRequest;
import com.civia.interventionservice.dto.TaskResponse;
import com.civia.interventionservice.exception.ResourceNotFoundException;
import com.civia.interventionservice.repository.InterventionTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InterventionTaskService {
    private final InterventionTaskRepository repository;
    private final InterventionService interventionService;

    public InterventionTaskService(InterventionTaskRepository repository, InterventionService interventionService) {
        this.repository = repository;
        this.interventionService = interventionService;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> findAll(Long interventionId) {
        interventionService.getRequired(interventionId);
        return repository.findAllByInterventionIdOrderByIdAsc(interventionId).stream()
                .map(this::toResponse).toList();
    }

    public TaskResponse create(Long interventionId, TaskRequest request) {
        interventionService.requireModifiable(interventionId);
        InterventionTask task = new InterventionTask();
        task.setInterventionId(interventionId);
        apply(task, request);
        return toResponse(repository.save(task));
    }

    public TaskResponse update(Long id, TaskRequest request) {
        InterventionTask task = getRequired(id);
        interventionService.requireModifiable(task.getInterventionId());
        apply(task, request);
        return toResponse(repository.save(task));
    }

    public void delete(Long id) {
        InterventionTask task = getRequired(id);
        interventionService.requireModifiable(task.getInterventionId());
        repository.delete(task);
    }

    private InterventionTask getRequired(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task " + id + " was not found"));
    }

    private void apply(InterventionTask task, TaskRequest request) {
        task.setDescription(request.description().trim());
        task.setStatus(request.status() == null ? TaskStatus.PENDING : request.status());
        task.setDueDate(request.dueDate());
    }

    private TaskResponse toResponse(InterventionTask task) {
        return new TaskResponse(task.getId(), task.getInterventionId(), task.getDescription(),
                task.getStatus(), task.getDueDate());
    }
}

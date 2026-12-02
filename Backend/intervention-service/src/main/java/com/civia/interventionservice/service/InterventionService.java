
package com.civia.interventionservice.service;

import com.civia.interventionservice.domain.Intervention;
import com.civia.interventionservice.domain.InterventionStatus;
import com.civia.interventionservice.dto.InterventionRequest;
import com.civia.interventionservice.dto.InterventionResponse;
import com.civia.interventionservice.exception.ConflictException;
import com.civia.interventionservice.exception.ResourceNotFoundException;
import com.civia.interventionservice.repository.InterventionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class InterventionService {

    private final InterventionRepository repository;
    private final RestTemplate restTemplate;

    @Transactional(readOnly = true)
    public List<InterventionResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public InterventionResponse findById(Long id) {
        return toResponse(getRequired(id));
    }

    public InterventionResponse create(InterventionRequest request) {
        checkIncidentExists(request.incidentId());

        Intervention intervention = new Intervention();
        apply(intervention, request);

        if (intervention.getStatus() == InterventionStatus.COMPLETED
                || intervention.getStatus() == InterventionStatus.CANCELLED) {
            intervention.setClosedAt(LocalDateTime.now());
        }

        return toResponse(repository.save(intervention));
    }

    public InterventionResponse update(Long id, InterventionRequest request) {
        Intervention intervention = getRequired(id);

        checkIncidentExists(request.incidentId());

        apply(intervention, request);
        intervention.setClosedAt(
                isClosed(intervention.getStatus()) ? LocalDateTime.now() : null
        );

        return toResponse(repository.save(intervention));
    }

    public void cancel(Long id) {
        Intervention intervention = getRequired(id);

        if (intervention.getStatus() == InterventionStatus.COMPLETED) {
            throw new ConflictException("A completed intervention cannot be cancelled");
        }

        if (intervention.getStatus() != InterventionStatus.CANCELLED) {
            intervention.setStatus(InterventionStatus.CANCELLED);
            intervention.setClosedAt(LocalDateTime.now());
            repository.save(intervention);
        }
    }

    public Intervention getRequired(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Intervention " + id + " was not found"));
    }

    public void requireModifiable(Long id) {
        Intervention intervention = getRequired(id);

        if (isClosed(intervention.getStatus())) {
            throw new ConflictException("A closed intervention cannot be modified");
        }
    }

    private void checkIncidentExists(Long incidentId) {
        try {
            restTemplate.getForObject(
                    "http://citizen-engagement-service/api/posts/incident/{incidentId}",
                    Object.class,
                    incidentId
            );
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException(
                    "Incident not found in Citizen Engagement Service: " + incidentId
            );
        } catch (RestClientException e) {
            throw new IllegalStateException(
                    "Impossible de contacter Citizen Engagement Service", e
            );
        }
    }

    private void apply(Intervention intervention, InterventionRequest request) {
        intervention.setIncidentId(request.incidentId());
        intervention.setDepartmentId(request.departmentId());
        intervention.setTitle(request.title().trim());
        intervention.setDescription(request.description());
        intervention.setPlannedAt(request.plannedAt());

        if (request.status() != null) {
            intervention.setStatus(request.status());
        } else if (intervention.getStatus() == null) {
            intervention.setStatus(InterventionStatus.PLANNED);
        }
    }

    private boolean isClosed(InterventionStatus status) {
        return status == InterventionStatus.COMPLETED
                || status == InterventionStatus.CANCELLED;
    }

    private InterventionResponse toResponse(Intervention intervention) {
        return new InterventionResponse(
                intervention.getId(),
                intervention.getIncidentId(),
                intervention.getDepartmentId(),
                intervention.getTitle(),
                intervention.getDescription(),
                intervention.getStatus(),
                intervention.getPlannedAt(),
                intervention.getClosedAt()
        );
    }
}

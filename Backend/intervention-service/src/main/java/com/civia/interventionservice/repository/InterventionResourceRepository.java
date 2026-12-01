package com.civia.interventionservice.repository;

import com.civia.interventionservice.domain.InterventionResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterventionResourceRepository extends JpaRepository<InterventionResource, Long> {
    List<InterventionResource> findAllByInterventionIdOrderByIdAsc(Long interventionId);

    boolean existsByInterventionIdAndResourceId(Long interventionId, Long resourceId);

    boolean existsByInterventionIdAndResourceIdAndIdNot(Long interventionId, Long resourceId, Long id);
}

package com.civia.interventionservice.repository;

import com.civia.interventionservice.domain.InterventionEvidence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterventionEvidenceRepository extends JpaRepository<InterventionEvidence, Long> {
    List<InterventionEvidence> findAllByInterventionIdOrderByIdAsc(Long interventionId);
}

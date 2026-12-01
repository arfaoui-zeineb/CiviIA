package com.civia.interventionservice.repository;

import com.civia.interventionservice.domain.InterventionTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterventionTaskRepository extends JpaRepository<InterventionTask, Long> {
    List<InterventionTask> findAllByInterventionIdOrderByIdAsc(Long interventionId);
}

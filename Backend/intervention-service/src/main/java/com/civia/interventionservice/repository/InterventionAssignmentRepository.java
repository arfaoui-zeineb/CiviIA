package com.civia.interventionservice.repository;

import com.civia.interventionservice.domain.InterventionAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterventionAssignmentRepository extends JpaRepository<InterventionAssignment, Long> {
    List<InterventionAssignment> findAllByInterventionIdOrderByIdAsc(Long interventionId);

    boolean existsByInterventionIdAndEmployeeId(Long interventionId, Long employeeId);

    boolean existsByInterventionIdAndEmployeeIdAndIdNot(Long interventionId, Long employeeId, Long id);
}

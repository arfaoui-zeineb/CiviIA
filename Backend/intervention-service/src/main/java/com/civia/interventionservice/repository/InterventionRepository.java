package com.civia.interventionservice.repository;

import com.civia.interventionservice.domain.Intervention;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterventionRepository extends JpaRepository<Intervention, Long> {
}

package com.civia.infrastructureservice.repository;

import com.civia.infrastructureservice.model.Equipment;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EquipmentRepository extends MongoRepository<Equipment, String> {

    boolean existsByReference(String reference);
}
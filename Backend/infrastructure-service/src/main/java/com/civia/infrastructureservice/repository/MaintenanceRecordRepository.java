package com.civia.infrastructureservice.repository;

import com.civia.infrastructureservice.model.MaintenanceRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MaintenanceRecordRepository extends MongoRepository<MaintenanceRecord, String> {

    Page<MaintenanceRecord> findByEquipmentId(String equipmentId, Pageable pageable);
}

package com.civicpulse.communication.repository;

import com.civicpulse.communication.domain.entity.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByAnnouncement_Id(Long announcementId);
}


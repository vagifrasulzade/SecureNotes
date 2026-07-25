package com.securenotes.repository;



import com.securenotes.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    Page<AuditLog> findAllByNoteIdOrderByCreatedAtDesc(UUID noteId, Pageable pageable);
}

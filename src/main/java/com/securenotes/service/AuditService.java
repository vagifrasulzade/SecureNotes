package com.securenotes.service;

import com.securenotes.entity.AuditLog;
import com.securenotes.enums.AuditEventType;
import com.securenotes.mapper.AuditLogMapper;
import com.securenotes.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {
    private final AuditLogRepository repo;
    private final AuditLogMapper mapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuditEventType type, UUID noteId, UUID actorId, UUID targetUserId, String details) {
        AuditLog auditLog = mapper.toEntity(type, noteId, actorId, targetUserId, details);
        repo.save(auditLog);
        log.info("audit event={} note={} actor={} target={} details={}",
                type, noteId, actorId, targetUserId, details);

    }



}

package com.securenotes.mapper;

import com.securenotes.entity.AuditLog;
import com.securenotes.enums.AuditEventType;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuditLogMapper {
    public AuditLog toEntity(
            AuditEventType type,
            UUID noteId,
            UUID actorId,
            UUID targetUserId,
            String details
    ) {
        return AuditLog.builder()
                .eventType(type)
                .noteId(noteId)
                .actorId(actorId)
                .targetUserId(targetUserId)
                .details(details)
                .build();
    }
}

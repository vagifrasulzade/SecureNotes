package com.securenotes.entity;


import com.securenotes.enums.AuditEventType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type",nullable = false,updatable = false,length = 40)
    private AuditEventType eventType;

    @Column(name = "note_id",updatable = false)
    private UUID noteId;

    @Column(name = "actor_id",updatable = false)
    private UUID actorId;

    @Column(name = "target_user_id", updatable = false)
    private UUID targetUserId;

    @Column(name = "details", updatable = false, length = 512)
    private String details;

    private Instant createdAt;

    @PrePersist
    void prePersist(){
        if(createdAt == null) createdAt = Instant.now();
    }



}

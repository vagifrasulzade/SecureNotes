package com.securenotes.entity;


import jakarta.persistence.*;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "notes")
public class Note {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    private User owner;

    @Column(name = "title_ct", nullable = false,columnDefinition = "text")
    private String titleCiphertext;

    @Column(name = "content_ct", nullable = false,columnDefinition = "text")
    private String contentCiphertext;

    @Column(name = "version", nullable = false)
    private int version;

    @Column(name = "created_at", nullable = false,updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void prePersist(){
        Instant now = Instant.now();
        if(createdAt == null) createdAt = now;
        updatedAt = now;
        if(version == 0) version = 1;
    }

    @PreUpdate
    void preUpdate(){
        updatedAt = Instant.now();
    }




}

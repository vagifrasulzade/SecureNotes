package com.securenotes.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;


@Table(name = "note_versions")
@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class NoteVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "note_id", nullable = false, updatable = false)
    private Note note;

    @Column(name = "version_number", nullable = false, updatable = false)
    private int versionNumber;

    @Column(name = "title_ct", nullable = false, updatable = false, columnDefinition = "text")
    private String titleCiphertext;

    @Column(name = "content_ct", nullable = false, updatable = false, columnDefinition = "text")
    private String contentCiphertext;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "edited_by", nullable = false, updatable = false)
    private User editedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }

}

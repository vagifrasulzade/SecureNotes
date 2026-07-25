package com.securenotes.dto.note;


import com.securenotes.enums.SharePermission;

import java.time.Instant;
import java.util.UUID;

public record NoteResponse(
        UUID id,
        String title,
        String content,
        UUID ownerId,
        String ownerUsername,
        String accessRole,
        int version,
        Instant createdAt,
        Instant updatedAt
) {
    public static NoteResponse forOwner(UUID id, String title, String content,
                                        UUID ownerId, String ownerUsername,
                                        int version, Instant createdAt, Instant updatedAt) {
        return new NoteResponse(id, title, content, ownerId, ownerUsername,
                "OWNER", version, createdAt, updatedAt);
    }

    public static NoteResponse forRecipient(UUID id, String title, String content,
                                            UUID ownerId, String ownerUsername,
                                            SharePermission perm,
                                            int version, Instant createdAt, Instant updatedAt) {
        return new NoteResponse(id, title, content, ownerId, ownerUsername,
                perm.name(), version, createdAt, updatedAt);
    }
}

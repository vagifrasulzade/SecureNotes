package com.securenotes.dto.note;

import java.time.Instant;
import java.util.UUID;

public record NoteVersionResponse(
        UUID versionId,
        int versionNumber,
        String title,
        String content,
        UUID editedById,
        String editedByUsername,
        Instant createdAt
) {}

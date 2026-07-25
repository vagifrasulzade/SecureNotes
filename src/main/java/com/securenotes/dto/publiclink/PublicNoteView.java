package com.securenotes.dto.publiclink;

import java.time.Instant;

public record PublicNoteView(
        String title,
        String content,
        String ownerUsername,
        Instant updatedAt
) {}

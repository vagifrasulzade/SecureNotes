package com.securenotes.dto.note;

import java.time.Instant;
import java.util.UUID;

public record NoteSummary(
        UUID id,
        String title,
        UUID ownerId,
        String ownerUsername,
        String accessRole,
        int version,
        Instant updatedAt
) {}

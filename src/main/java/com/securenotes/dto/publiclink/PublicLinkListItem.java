package com.securenotes.dto.publiclink;

import java.time.Instant;
import java.util.UUID;

public record PublicLinkListItem(
        UUID id,
        UUID noteId,
        Instant expiresAt,
        boolean revoked,
        Instant createdAt
) {}

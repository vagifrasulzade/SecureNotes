package com.securenotes.dto.publiclink;

import java.time.Instant;
import java.util.UUID;

public record PublicLinkResponse(
        UUID id,
        UUID noteId,
        String token,
        String url,
        Instant expiresAt,
        boolean revoked,
        Instant createdAt
) {}

package com.securenotes.dto.share;

import com.securenotes.enums.SharePermission;

import java.time.Instant;
import java.util.UUID;

public record ShareResponse(
        UUID shareId,
        UUID noteId,
        UUID recipientId,
        String recipientUsername,
        SharePermission permission,
        Instant expiresAt,
        Instant createdAt
) {
}

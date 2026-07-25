package com.securenotes.dto.publiclink;

import jakarta.validation.constraints.Positive;

public record CreatePublicLinkRequest(
        @Positive Long expiresInSeconds
) {}

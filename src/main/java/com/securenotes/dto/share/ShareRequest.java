package com.securenotes.dto.share;

import com.securenotes.enums.SharePermission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ShareRequest(
        @NotBlank String recipientUsername,
        @NotNull SharePermission permission,
        @Positive Long expiresInSeconds
) {
}

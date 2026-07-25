package com.securenotes.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Email @Size(min = 3,max = 200)
        String email,

        
        @NotBlank @Size(min = 8, max = 100)
        String password,

        @NotBlank @Size(min = 4, max = 70)
        @Pattern(regexp = "^[a-zA-Z0-9_.-]+$", message = "username may contain letters, digits, . _ -")
        String username
) {
}

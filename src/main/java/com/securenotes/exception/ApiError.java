package com.securenotes.exception;

import java.time.Instant;
import java.util.List;
import java.util.Map;


public record ApiError(
        String title,
        int status,
        String detail,
        String path,
        Instant timestamp,
        List<Map<String, String>> errors
) {
    public static ApiError of(String title, int status, String detail, String path) {
        return new ApiError(title, status, detail, path, Instant.now(), null);
    }

    public static ApiError of(String title, int status, String detail, String path,
                              List<Map<String, String>> errors) {
        return new ApiError(title, status, detail, path, Instant.now(), errors);
    }
}

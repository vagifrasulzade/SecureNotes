package com.securenotes.controller;

import com.securenotes.dto.share.ShareRequest;
import com.securenotes.dto.share.ShareResponse;
import com.securenotes.security.AuthUtil;
import com.securenotes.service.ShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Sharing")
@RestController
@RequestMapping("/api/notes/{noteId}/shares")
@RequiredArgsConstructor
public class ShareController {

    private final ShareService shares;

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Share created or updated"),
            @ApiResponse(responseCode = "403", description = "Not owner"),
            @ApiResponse(responseCode = "404", description = "Note or recipient not found"),
            @ApiResponse(responseCode = "409", description = "Cannot share with yourself")
    })
    @PostMapping
    public ShareResponse share(@PathVariable UUID noteId, @Valid @RequestBody ShareRequest req) {
        return shares.share(noteId, req, AuthUtil.currentUser());
    }

    @GetMapping
    public List<ShareResponse> list(@PathVariable UUID noteId) {
        return shares.list(noteId, AuthUtil.currentUser());
    }

    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Revoked"),
            @ApiResponse(responseCode = "403", description = "Not owner"),
            @ApiResponse(responseCode = "404", description = "Note or share not found")
    })
    @DeleteMapping("/{recipientId}")
    public ResponseEntity<Void> revoke(@PathVariable UUID noteId, @PathVariable UUID recipientId) {
        shares.revoke(noteId, recipientId, AuthUtil.currentUser());
        return ResponseEntity.noContent().build();
    }
}

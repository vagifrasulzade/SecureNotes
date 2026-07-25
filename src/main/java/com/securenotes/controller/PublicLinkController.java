package com.securenotes.controller;

import com.securenotes.dto.publiclink.CreatePublicLinkRequest;
import com.securenotes.dto.publiclink.PublicLinkListItem;
import com.securenotes.dto.publiclink.PublicLinkResponse;
import com.securenotes.dto.publiclink.PublicNoteView;
import com.securenotes.security.AuthUtil;
import com.securenotes.service.PublicLinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Public links")
@RestController
@RequiredArgsConstructor
public class PublicLinkController {

    private final PublicLinkService links;

    @PostMapping("/api/notes/{noteId}/public-links")
    public ResponseEntity<PublicLinkResponse> create(@PathVariable UUID noteId,
                                                     @Valid @RequestBody CreatePublicLinkRequest req) {
        return ResponseEntity.status(201).body(links.create(noteId, req, AuthUtil.currentUser()));
    }

    @GetMapping("/api/notes/{noteId}/public-links")
    public List<PublicLinkListItem> list(@PathVariable UUID noteId) {
        return links.list(noteId, AuthUtil.currentUser());
    }

    @DeleteMapping("/api/notes/{noteId}/public-links/{linkId}")
    public ResponseEntity<Void> revoke(@PathVariable UUID noteId, @PathVariable UUID linkId) {
        links.revoke(noteId, linkId, AuthUtil.currentUser());
        return ResponseEntity.noContent().build();
    }

    @SecurityRequirements   // no bearer required
    @GetMapping("/api/public/notes/{token}")
    public PublicNoteView resolve(@PathVariable String token) {
        return links.resolve(token);
    }
}

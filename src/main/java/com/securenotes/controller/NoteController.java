package com.securenotes.controller;

import com.securenotes.dto.note.CreateNoteRequest;
import com.securenotes.dto.note.NoteResponse;
import com.securenotes.dto.note.NoteSummary;
import com.securenotes.dto.note.UpdateNoteRequest;
import com.securenotes.security.AuthUtil;
import com.securenotes.service.NoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notes")
@Tag(name = "Notes")
public class NoteController {
    private final NoteService notes;

    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Note created"),
            @ApiResponse(responseCode = "400", description = "Validation failure"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    @PostMapping
    public ResponseEntity<NoteResponse> create(@Valid @RequestBody CreateNoteRequest req) {
        NoteResponse res = notes.create(req, AuthUtil.currentUser());
        return ResponseEntity.status(201).body(res);
    }

    @GetMapping
    public Page<NoteSummary> listOwn(@ParameterObject Pageable pageable) {
        return notes.listOwn(AuthUtil.currentUser(), pageable);
    }

    @GetMapping("/shared-with-me")
    public Page<NoteSummary> listShared(@ParameterObject Pageable pageable) {
        return notes.listSharedWithMe(AuthUtil.currentUser(), pageable);
    }


    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Decrypted note"),
            @ApiResponse(responseCode = "404", description = "Not found or no access")
    })
    @GetMapping("/{id}")
    public NoteResponse get(@PathVariable UUID id) {
        return notes.get(id, AuthUtil.currentUser());
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Updated"),
            @ApiResponse(responseCode = "403", description = "Insufficient permission"),
            @ApiResponse(responseCode = "404", description = "Not found or no access")
    })
    @PutMapping("/{id}")
    public NoteResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateNoteRequest req) {
        return notes.update(id, req, AuthUtil.currentUser());
    }

    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Deleted"),
            @ApiResponse(responseCode = "403", description = "Only owner may delete"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        notes.delete(id, AuthUtil.currentUser());
        return ResponseEntity.noContent().build();
    }





}

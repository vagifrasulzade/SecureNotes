package com.securenotes.controller;

import com.securenotes.dto.note.NoteResponse;
import com.securenotes.dto.note.NoteVersionResponse;
import com.securenotes.security.AuthUtil;
import com.securenotes.service.VersionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Version history")
@RestController
@RequestMapping("/api/notes/{noteId}/versions")
@RequiredArgsConstructor
public class VersionController {

    private final VersionService versions;

    @GetMapping
    public List<NoteVersionResponse> list(@PathVariable UUID noteId) {
        return versions.list(noteId, AuthUtil.currentUser());
    }

    @GetMapping("/{versionNumber}")
    public NoteVersionResponse get(@PathVariable UUID noteId, @PathVariable int versionNumber) {
        return versions.get(noteId, versionNumber, AuthUtil.currentUser());
    }

    @PostMapping("/{versionNumber}/restore")
    public NoteResponse restore(@PathVariable UUID noteId, @PathVariable int versionNumber) {
        return versions.restore(noteId, versionNumber, AuthUtil.currentUser());
    }
}

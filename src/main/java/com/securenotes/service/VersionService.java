package com.securenotes.service;

import com.securenotes.crypto.AesGcmEncryptor;
import com.securenotes.dto.note.NoteResponse;
import com.securenotes.dto.note.NoteVersionResponse;
import com.securenotes.entity.Note;
import com.securenotes.entity.NoteVersion;
import com.securenotes.entity.User;
import com.securenotes.enums.AuditEventType;
import com.securenotes.exception.NotFoundException;
import com.securenotes.mapper.VersionMapper;
import com.securenotes.service.NoteService.Access;
import com.securenotes.service.NoteService.Level;
import com.securenotes.repository.NoteRepository;
import com.securenotes.repository.NoteVersionRepository;
import com.securenotes.repository.UserRepository;
import com.securenotes.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VersionService {

    private final NoteService noteService;
    private final NoteRepository notes;
    private final NoteVersionRepository versions;
    private final UserRepository users;
    private final AesGcmEncryptor crypto;
    private final AuditService audit;
    private final VersionMapper mapper;

    @Transactional(readOnly = true)
    public List<NoteVersionResponse> list(UUID noteId, AuthenticatedUser caller) {
        Note n = noteService.requireNote(noteId);
        noteService.resolveAccess(n, caller.id()).requireAtLeast(Level.READ, noteId);

        return versions.findAllByNote_IdOrderByVersionNumberDesc(noteId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NoteVersionResponse get(UUID noteId, int versionNumber, AuthenticatedUser caller) {
        Note n = noteService.requireNote(noteId);
        noteService.resolveAccess(n, caller.id()).requireAtLeast(Level.READ, noteId);

        NoteVersion v = versions.findByNote_IdAndVersionNumber(noteId, versionNumber)
                .orElseThrow(() -> new NotFoundException("Version not found"));
        return mapper.toResponse(v);
    }


    @Transactional
    public NoteResponse restore(UUID noteId, int versionNumber, AuthenticatedUser caller) {
        Note n = noteService.requireNote(noteId);
        Access a = noteService.resolveAccess(n, caller.id());
        a.requireAtLeast(Level.EDIT, noteId);

        NoteVersion v = versions.findByNote_IdAndVersionNumber(noteId, versionNumber)
                .orElseThrow(() -> new NotFoundException("Version not found"));

        n.setTitleCiphertext(v.getTitleCiphertext());
        n.setContentCiphertext(v.getContentCiphertext());
        n.setVersion(n.getVersion() + 1);
        n = notes.save(n);

        User editor = users.getReferenceById(caller.id());
        versions.save(NoteVersion.builder()
                .note(n)
                .versionNumber(n.getVersion())
                .titleCiphertext(n.getTitleCiphertext())
                .contentCiphertext(n.getContentCiphertext())
                .editedBy(editor)
                .build());

        audit.record(AuditEventType.NOTE_RESTORED, noteId, caller.id(), null,
                "restoredFrom=" + versionNumber + " newVersion=" + n.getVersion());

        String title = crypto.decrypt(n.getTitleCiphertext());
        String content = crypto.decrypt(n.getContentCiphertext());

        return mapper.toNoteResponse(n, title, content);
    }


}


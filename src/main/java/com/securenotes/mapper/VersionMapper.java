package com.securenotes.mapper;

import com.securenotes.crypto.AesGcmEncryptor;
import com.securenotes.dto.note.NoteResponse;
import com.securenotes.dto.note.NoteVersionResponse;
import com.securenotes.entity.Note;
import com.securenotes.entity.NoteVersion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VersionMapper {

    private final AesGcmEncryptor crypto;

    public NoteVersionResponse toResponse(NoteVersion v) {
        return new NoteVersionResponse(
                v.getId(),
                v.getVersionNumber(),
                crypto.decrypt(v.getTitleCiphertext()),
                crypto.decrypt(v.getContentCiphertext()),
                v.getEditedBy().getId(),
                v.getEditedBy().getUsername(),
                v.getCreatedAt()
        );
    }

    public NoteResponse toNoteResponse(Note n, String title, String content) {
        return NoteResponse.forOwner(
                n.getId(),
                title,
                content,
                n.getOwner().getId(),
                n.getOwner().getUsername(),
                n.getVersion(),
                n.getCreatedAt(),
                n.getUpdatedAt()
        );
    }
}
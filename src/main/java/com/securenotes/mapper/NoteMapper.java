package com.securenotes.mapper;

import com.securenotes.dto.note.NoteResponse;
import com.securenotes.dto.note.NoteSummary;
import com.securenotes.entity.Note;
import com.securenotes.enums.SharePermission;
import org.springframework.stereotype.Component;

@Component
public class NoteMapper {


    public NoteResponse toOwnerResponse(
            Note note,
            String title,
            String content,
            String username
    ) {
        return NoteResponse.forOwner(
                note.getId(),
                title,
                content,
                note.getOwner().getId(),
                username,
                note.getVersion(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }


    public NoteResponse toRecipientResponse(
            Note note,
            String title,
            String content,
            String username,
            SharePermission permission
    ) {
        return NoteResponse.forRecipient(
                note.getId(),
                title,
                content,
                note.getOwner().getId(),
                username,
                permission,
                note.getVersion(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }


    public NoteSummary toSummary(
            Note note,
            String title,
            String role
    ) {
        return new NoteSummary(
                note.getId(),
                title,
                note.getOwner().getId(),
                note.getOwner().getUsername(),
                role,
                note.getVersion(),
                note.getUpdatedAt()
        );
    }
}

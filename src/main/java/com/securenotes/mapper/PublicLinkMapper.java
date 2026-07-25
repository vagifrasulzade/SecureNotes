package com.securenotes.mapper;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.securenotes.dto.publiclink.PublicLinkListItem;
import com.securenotes.dto.publiclink.PublicLinkResponse;
import com.securenotes.dto.publiclink.PublicNoteView;
import com.securenotes.entity.Note;
import com.securenotes.entity.PublicLink;

@Component
public class PublicLinkMapper {

    public PublicLinkResponse toResponse(
            PublicLink link,
            UUID noteId,
            String token,
            String url
    ) {
        return new PublicLinkResponse(
                link.getId(),
                noteId,
                token,
                url,
                link.getExpiresAt(),
                link.isRevoked(),
                link.getCreatedAt()
        );
    }

    public PublicLinkListItem toListItem(
            PublicLink link,
            UUID noteId
    ) {
        return new PublicLinkListItem(
                link.getId(),
                noteId,
                link.getExpiresAt(),
                link.isRevoked(),
                link.getCreatedAt()
        );
    }

    public PublicNoteView toPublicNoteView(
            Note note,
            String title,
            String content
    ) {
        return new PublicNoteView(
                title,
                content,
                note.getOwner().getUsername(),
                note.getUpdatedAt()
        );
    }
}
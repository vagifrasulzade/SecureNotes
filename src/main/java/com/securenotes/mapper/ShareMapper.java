package com.securenotes.mapper;

import com.securenotes.dto.share.ShareResponse;
import com.securenotes.entity.NoteShare;
import org.springframework.stereotype.Component;

@Component
public class ShareMapper {

    public ShareResponse toResponse(NoteShare s) {
        return new ShareResponse(
                s.getId(),
                s.getNote().getId(),
                s.getRecipient().getId(),
                s.getRecipient().getUsername(),
                s.getPermission(),
                s.getExpiresAt(),
                s.getCreatedAt());
    }
}

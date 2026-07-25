package com.securenotes.service;

import com.securenotes.dto.share.ShareRequest;
import com.securenotes.dto.share.ShareResponse;
import com.securenotes.entity.Note;
import com.securenotes.entity.NoteShare;
import com.securenotes.entity.User;
import com.securenotes.enums.AuditEventType;
import com.securenotes.exception.ConflictException;
import com.securenotes.exception.ForbiddenException;
import com.securenotes.exception.NotFoundException;
import com.securenotes.mapper.ShareMapper;
import com.securenotes.repository.NoteShareRepository;
import com.securenotes.repository.UserRepository;
import com.securenotes.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShareService {

    private final NoteService noteService;
    private final NoteShareRepository shares;
    private final UserRepository users;
    private final AuditService audit;
    private final ShareMapper mapper;

    @Transactional
    public ShareResponse share(UUID noteId, ShareRequest req, AuthenticatedUser caller) {
        Note note = noteService.requireNote(noteId);
        requireOwner(note, caller);

        User recipient = users.findByUsername(req.recipientUsername())
                .orElseThrow(() -> new NotFoundException("Recipient user not found"));

        if (recipient.getId().equals(caller.id())) {
            throw new ConflictException("Cannot share a note with yourself");
        }

        Instant expiresAt = req.expiresInSeconds() == null
                ? null
                : Instant.now().plusSeconds(req.expiresInSeconds());

        NoteShare share = shares.findByNote_IdAndRecipient_Id(noteId, recipient.getId())
                .orElseGet(() -> NoteShare.builder()
                        .note(note)
                        .recipient(recipient)
                        .build());

        boolean isNew = share.getId() == null;
        share.setPermission(req.permission());
        share.setExpiresAt(expiresAt);
        share = shares.save(share);

        audit.record(
                isNew ? AuditEventType.SHARE_GRANTED : AuditEventType.SHARE_UPDATED,
                noteId, caller.id(), recipient.getId(),
                "permission=" + req.permission() + (expiresAt != null ? " expiresAt=" + expiresAt : ""));

        return mapper.toResponse(share);
    }

    @Transactional(readOnly = true)
    public List<ShareResponse> list(UUID noteId, AuthenticatedUser caller) {
        Note note = noteService.requireNote(noteId);
        requireOwner(note, caller);
        return shares.findAllByNote_Id(noteId).stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public void revoke(UUID noteId, UUID recipientId, AuthenticatedUser caller) {
        Note note = noteService.requireNote(noteId);
        requireOwner(note, caller);

        NoteShare share = shares.findByNote_IdAndRecipient_Id(noteId, recipientId)
                .orElseThrow(() -> new NotFoundException("Share not found"));

        shares.delete(share);
        audit.record(AuditEventType.SHARE_REVOKED, noteId, caller.id(), recipientId,
                "permission=" + share.getPermission());
    }

    /** Runs every 5 minutes to sweep and audit shares whose expiresAt has passed. */
    @Scheduled(fixedDelayString = "PT5M")
    @Transactional
    public void expireShares() {
        Instant now = Instant.now();
        List<NoteShare> all = shares.findAll();
        for (NoteShare s : all) {
            if (s.getExpiresAt() != null && !s.isActive(now)) {
                UUID noteId = s.getNote().getId();
                UUID recipientId = s.getRecipient().getId();
                shares.delete(s);
                audit.record(AuditEventType.SHARE_EXPIRED, noteId, null, recipientId,
                        "permission=" + s.getPermission());
                log.info("Auto-expired share note={} recipient={}", noteId, recipientId);
            }
        }
    }

    private void requireOwner(Note note, AuthenticatedUser caller) {
        if (!note.getOwner().getId().equals(caller.id())) {
            throw new ForbiddenException("Only the note owner can manage shares");
        }
    }
}

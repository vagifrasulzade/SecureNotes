package com.securenotes.service;


import com.securenotes.config.AppProperties;
import com.securenotes.crypto.AesGcmEncryptor;
import com.securenotes.dto.publiclink.CreatePublicLinkRequest;
import com.securenotes.dto.publiclink.PublicLinkListItem;
import com.securenotes.dto.publiclink.PublicLinkResponse;
import com.securenotes.dto.publiclink.PublicNoteView;
import com.securenotes.entity.Note;
import com.securenotes.entity.PublicLink;
import com.securenotes.entity.User;
import com.securenotes.enums.AuditEventType;
import com.securenotes.exception.ForbiddenException;
import com.securenotes.exception.NotFoundException;
import com.securenotes.mapper.PublicLinkMapper;
import com.securenotes.repository.PublicLinkRepository;
import com.securenotes.repository.UserRepository;
import com.securenotes.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PublicLinkService {

    private static final int TOKEN_BYTES = 32;

    private final NoteService noteService;
    private final PublicLinkRepository links;
    private final UserRepository users;
    private final AesGcmEncryptor crypto;
    private final AuditService audit;
    private final AppProperties props;
    private final SecureRandom random = new SecureRandom();
    private final PublicLinkMapper mapper;

    @Transactional
    public PublicLinkResponse create(UUID noteId, CreatePublicLinkRequest req, AuthenticatedUser caller) {
        Note note = noteService.requireNote(noteId);
        if (!note.getOwner().getId().equals(caller.id())) {
            throw new ForbiddenException("Only the note owner can create public links");
        }

        byte[] raw = new byte[TOKEN_BYTES];
        random.nextBytes(raw);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        String tokenHash = sha256Hex(token);

        Instant expiresAt = req.expiresInSeconds() == null
                ? null
                : Instant.now().plusSeconds(req.expiresInSeconds());

        User creator = users.getReferenceById(caller.id());
        PublicLink link = links.save(PublicLink.builder()
                .note(note)
                .tokenHash(tokenHash)
                .expiresAt(expiresAt)
                .revoked(false)
                .createdBy(creator)
                .build());

        audit.record(AuditEventType.PUBLIC_LINK_CREATED, noteId, caller.id(), null,
                expiresAt != null ? "expiresAt=" + expiresAt : null);

        String url = props.getPublicLink().getBaseUrl() + "/" + token;
        return mapper.toResponse(
                link,
                noteId,
                token,
                url
        );
    }

    @Transactional(readOnly = true)
    public List<PublicLinkListItem> list(UUID noteId, AuthenticatedUser caller) {
        Note note = noteService.requireNote(noteId);
        if (!note.getOwner().getId().equals(caller.id())) {
            throw new ForbiddenException("Only the note owner can list public links");
        }
        return links.findAllByNote_Id(noteId).stream()
                .map(link -> mapper.toListItem(link, noteId))
                .toList();
    }

    @Transactional
    public void revoke(UUID noteId, UUID linkId, AuthenticatedUser caller) {
        Note note = noteService.requireNote(noteId);
        if (!note.getOwner().getId().equals(caller.id())) {
            throw new ForbiddenException("Only the note owner can revoke public links");
        }
        PublicLink link = links.findById(linkId)
                .orElseThrow(() -> new NotFoundException("Public link not found"));
        if (!link.getNote().getId().equals(noteId)) {
            throw new NotFoundException("Public link not found");
        }
        if (!link.isRevoked()) {
            link.setRevoked(true);
            links.save(link);
            audit.record(AuditEventType.PUBLIC_LINK_REVOKED, noteId, caller.id(), null, null);
        }
    }

    @Transactional
    public PublicNoteView resolve(String token) {
        String hash = sha256Hex(token);
        PublicLink link = links.findByTokenHash(hash)
                .orElseThrow(() -> new NotFoundException("Link not found"));
        if (!link.isUsable(Instant.now())) {
            throw new NotFoundException("Link not found");
        }

        Note n = link.getNote();
        audit.record(AuditEventType.PUBLIC_LINK_ACCESSED, n.getId(), null, null, null);

        String title = crypto.decrypt(n.getTitleCiphertext());
        String content = crypto.decrypt(n.getContentCiphertext());

        return mapper.toPublicNoteView(
                n,
                title,
                content
        );
    }

    private static String sha256Hex(String s) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}

package com.securenotes.service;

import com.securenotes.crypto.AesGcmEncryptor;
import com.securenotes.dto.note.CreateNoteRequest;
import com.securenotes.dto.note.NoteResponse;
import com.securenotes.dto.note.NoteSummary;
import com.securenotes.dto.note.UpdateNoteRequest;
import com.securenotes.entity.Note;
import com.securenotes.entity.NoteShare;
import com.securenotes.entity.NoteVersion;
import com.securenotes.entity.User;
import com.securenotes.enums.AuditEventType;
import com.securenotes.enums.SharePermission;
import com.securenotes.exception.ForbiddenException;
import com.securenotes.exception.NotFoundException;
import com.securenotes.mapper.NoteMapper;
import com.securenotes.repository.NoteRepository;
import com.securenotes.repository.NoteShareRepository;
import com.securenotes.repository.NoteVersionRepository;
import com.securenotes.repository.UserRepository;
import com.securenotes.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository notes;
    private final NoteShareRepository shares;
    private final NoteVersionRepository versions;
    private final UserRepository users;
    private final AesGcmEncryptor crypto;
    private final AuditService audit;
    private final NoteMapper mapper;

    // ---------------- create / read / update / delete ----------------

    @Transactional
    public NoteResponse create(CreateNoteRequest req, AuthenticatedUser caller) {
        User owner = users.getReferenceById(caller.id());
        Note n = Note.builder()
                .owner(owner)
                .titleCiphertext(crypto.encrypt(req.title()))
                .contentCiphertext(crypto.encrypt(req.content()))
                .version(1)
                .build();
        n = notes.save(n);
        snapshot(n, owner);
        audit.record(AuditEventType.NOTE_CREATED, n.getId(), caller.id(), null, null);
        return mapper.toOwnerResponse(n, req.title(), req.content(), caller.username());
    }

    @Transactional(readOnly = true)
    public NoteResponse get(UUID noteId, AuthenticatedUser caller) {
        Note n = requireNote(noteId);
        Access a = resolveAccess(n, caller.id());
        a.requireAtLeast(Level.READ, noteId);

        String title = crypto.decrypt(n.getTitleCiphertext());
        String content = crypto.decrypt(n.getContentCiphertext());
        String ownerUsername = n.getOwner().getUsername();

        return a.role() == Level.OWNER
                ? mapper.toOwnerResponse(n, title, content, ownerUsername)
                : mapper.toRecipientResponse(n, title, content, ownerUsername, a.share().getPermission());
    }

    @Transactional(readOnly = true)
    public Page<NoteSummary> listOwn(AuthenticatedUser caller, Pageable pageable) {
        return notes.findAllByOwner_Id(caller.id(), pageable)
                .map(n -> mapper.toSummary(n, crypto.decrypt(n.getTitleCiphertext()), "OWNER"));
    }

    @Transactional(readOnly = true)
    public Page<NoteSummary> listSharedWithMe(AuthenticatedUser caller, Pageable pageable) {
        return notes.findSharedWith(caller.id(), pageable)
                .map(n -> {
                    SharePermission perm = shares.findByNote_IdAndRecipient_Id(n.getId(), caller.id())
                            .map(NoteShare::getPermission)
                            .orElse(SharePermission.READ);
                    return mapper.toSummary(n, crypto.decrypt(n.getTitleCiphertext()), perm.name());
                });
    }

    @Transactional
    public NoteResponse update(UUID noteId, UpdateNoteRequest req, AuthenticatedUser caller) {
        Note n = requireNote(noteId);
        Access a = resolveAccess(n, caller.id());
        a.requireAtLeast(Level.EDIT, noteId);

        n.setTitleCiphertext(crypto.encrypt(req.title()));
        n.setContentCiphertext(crypto.encrypt(req.content()));
        n.setVersion(n.getVersion() + 1);
        n = notes.save(n);

        User editor = users.getReferenceById(caller.id());
        snapshot(n, editor);
        audit.record(AuditEventType.NOTE_UPDATED, n.getId(), caller.id(), null,
                "version=" + n.getVersion());

        String ownerUsername = n.getOwner().getUsername();
        return a.role() == Level.OWNER
                ? mapper.toOwnerResponse(n, req.title(), req.content(), ownerUsername)
                : mapper.toRecipientResponse(n, req.title(), req.content(), ownerUsername, a.share().getPermission());
    }

    @Transactional
    public void delete(UUID noteId, AuthenticatedUser caller) {
        Note n = requireNote(noteId);
        if (!n.getOwner().getId().equals(caller.id())) {
            throw new ForbiddenException("Only the owner can delete this note");
        }
        // note_share / note_versions / public_links FK-ları ON DELETE CASCADE-dir
        // (V2 migration), ona görə asılı sətirlər DB səviyyəsində avtomatik silinir.
        notes.delete(n);
        audit.record(AuditEventType.NOTE_DELETED, noteId, caller.id(), null, null);
    }

    // ---------------- helpers ----------------

    /** Note-u yükləyir və ya 404 atır — mövcudluğu bu sərhəddən kənara sızdırmır. */
    public Note requireNote(UUID noteId) {
        return notes.findById(noteId)
                .orElseThrow(() -> new NotFoundException("Note not found"));
    }

    /** Avtorizasiya yoxlaması lazım olduqda PublicLinkService / VersionService də çağırır. */
    public Access resolveAccess(Note note, UUID userId) {
        if (note.getOwner().getId().equals(userId)) {
            return new Access(Level.OWNER, null);
        }
        NoteShare share = shares.findByNote_IdAndRecipient_Id(note.getId(), userId)
                .filter(s -> s.isActive(Instant.now()))
                .orElse(null);
        if (share == null) {
            return new Access(Level.NONE, null);
        }
        Level level = share.getPermission() == SharePermission.READ ? Level.READ : Level.EDIT;
        return new Access(level, share);
    }

    private void snapshot(Note n, User editor) {
        versions.save(NoteVersion.builder()
                .note(n)
                .versionNumber(n.getVersion())
                .titleCiphertext(n.getTitleCiphertext())
                .contentCiphertext(n.getContentCiphertext())
                .editedBy(editor)
                .build());
    }

    // ---------------- access model ----------------

    public enum Level { NONE, READ, EDIT, OWNER }

    public record Access(Level role, NoteShare share) {
        /**
         * Minimum səviyyəni tələb edir. NONE üçün 404 atır ki, note-un mövcudluğunu
         * avtorizasiyasız istifadəçiyə sızdırmayaq; giriş var, amma kifayət deyilsə 403.
         */
        public void requireAtLeast(Level required, UUID noteId) {
            if (role == Level.NONE) {
                throw new NotFoundException("Note not found");
            }
            if (role.ordinal() < required.ordinal()) {
                throw new ForbiddenException(
                        "Insufficient permission: need " + required + ", have " + role);
            }
        }
    }
}

package com.securenotes.repository;

import com.securenotes.entity.NoteShare;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface NoteShareRepository extends JpaRepository<NoteShare, UUID> {

    Optional<NoteShare> findByNote_IdAndRecipient_Id(UUID noteId, UUID recipientId);

    List<NoteShare> findAllByNote_Id(UUID noteId);

    void deleteByNote_IdAndRecipient_Id(UUID noteId, UUID recipientId);
}

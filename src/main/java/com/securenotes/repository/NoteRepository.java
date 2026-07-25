package com.securenotes.repository;

import com.securenotes.entity.Note;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface NoteRepository extends JpaRepository<Note, UUID> {

    Page<Note> findAllByOwner_Id(UUID ownerId, Pageable pageable);

    @Query("""
           select distinct n from Note n
             join NoteShare s on s.note = n
            where s.recipient.id = :recipientId
              and (s.expiresAt is null or s.expiresAt > current_timestamp)
           """)
    Page<Note> findSharedWith(UUID recipientId, Pageable pageable);
}

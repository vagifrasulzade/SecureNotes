package com.securenotes.repository;

import com.securenotes.entity.NoteVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoteVersionRepository extends JpaRepository<NoteVersion, UUID> {

    List<NoteVersion> findAllByNote_IdOrderByVersionNumberDesc(UUID noteId);

    Optional<NoteVersion> findByNote_IdAndVersionNumber(UUID noteId, int versionNumber);
}

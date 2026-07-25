package com.securenotes.repository;

import com.securenotes.entity.PublicLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PublicLinkRepository extends JpaRepository<PublicLink, UUID> {

    Optional<PublicLink> findByTokenHash(String tokenHash);

    List<PublicLink> findAllByNote_Id(UUID noteId);
}

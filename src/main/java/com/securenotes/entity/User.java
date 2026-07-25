package com.securenotes.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter @Setter
@Table(name = "users")
@NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @Column(nullable = false, unique = true, length = 200)
    private String email;

    @Column(nullable = false, length = 100,name = "password_hash")
    private String passwordHash;

    @Column(nullable = false, length = 100,unique = true)
    private String username;

    private Instant createdAt;

    @PrePersist
    void prePersist(){
        if(createdAt == null) createdAt = Instant.now();
    }


}

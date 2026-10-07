package com.platforms.quitly.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    private UUID refreshToken;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @ManyToOne
    private User user;
}
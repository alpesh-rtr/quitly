package com.platforms.quitly.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "urls")
@Data
public class Url {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    private String link;

    @Column(unique = true)
    private String shortCode;

    private String alias;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(nullable = true)
    private User user;
}
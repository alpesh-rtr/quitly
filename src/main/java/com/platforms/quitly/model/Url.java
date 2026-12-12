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
    private String url;

    @Column(unique = true)
    private String shortCode;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(nullable = true)
    private User user;
}
package com.platforms.quitly.model;

import com.platforms.quitly.enums.Provider;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

   @NotBlank
   @Column(unique = true)
   private String email;

   private String password;

   @Enumerated(EnumType.STRING)
   private Provider provider;

   private boolean emailVerified;

   private LocalDateTime createdAt;

   private boolean isPremium=false;
}
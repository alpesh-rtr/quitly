package com.platforms.quitly.repository;

import com.platforms.quitly.model.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UrlRepository extends JpaRepository<Url, UUID> {
    Optional<Url> findByShortCode(String shortCode);
    List<Url> findAllByUser_IdOrderByCreatedAtDesc(UUID userId);
    Optional<Url> findByShortCodeAndUser_Id(
            String shortCode,
            UUID userId
    );
}
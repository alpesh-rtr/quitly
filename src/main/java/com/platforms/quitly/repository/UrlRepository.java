package com.platforms.quitly.repository;

import com.platforms.quitly.model.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Modifying
    @Query("""
    UPDATE Url u
    SET u.clicks=u.clicks+1
    where u.shortCode= :code
""")
    int incrementClicks(@Param("code") String code);
}
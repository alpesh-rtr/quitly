package com.platforms.quitly.repository;

import com.platforms.quitly.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TokenRepository extends JpaRepository<RefreshToken, UUID> {

    RefreshToken findByRefreshToken(UUID token);

}
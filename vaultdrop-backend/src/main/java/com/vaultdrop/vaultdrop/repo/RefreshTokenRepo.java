package com.vaultdrop.vaultdrop.repo;

import com.vaultdrop.vaultdrop.model.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepo extends JpaRepository<RefreshToken,Long> {

    Optional<RefreshToken> findByToken(String token);
    void deleteByUserId(Long userId);

    // Check if token exists and not revoked
    boolean existsByTokenAndRevokedFalse(String token);
}

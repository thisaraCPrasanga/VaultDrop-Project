package com.vaultdrop.vaultdrop.repo;

import com.vaultdrop.vaultdrop.model.entity.Secrets;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface SecretRepository extends JpaRepository<Secrets,Long> {

    Optional<Secrets> findBySecretKey(String secretKey);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM secrets WHERE expiresAt < :now",nativeQuery = true)
    int deleteByExpiresAtBefore(@Param("now")LocalDateTime now);

}

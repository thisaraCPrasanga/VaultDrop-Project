package com.vaultdrop.vaultdrop.services;

import com.vaultdrop.vaultdrop.exception.SecretExpiredException;
import com.vaultdrop.vaultdrop.model.entity.Secrets;
import com.vaultdrop.vaultdrop.repo.SecretRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class CleanupServices {

    private final SecretRepository secretRepository;

    public void checkAndDeleteIfSecretExpired(Secrets secrets){
        if(secrets.getExpiresAt().isBefore(LocalDateTime.now())){
            secretRepository.delete(secrets);
            throw new SecretExpiredException(secrets.getSecretKey(),secrets.getExpiresAt());
        }
    }

    @Scheduled(cron = "0 */30 * * * *")
    @Transactional
    public void deleteExpirySecrets(){
        LocalDateTime now = LocalDateTime.now();
        int deleteCount = secretRepository.deleteByExpiresAtBefore(now);

        log.info("Deleted {} expired secrets",deleteCount);
    }


}

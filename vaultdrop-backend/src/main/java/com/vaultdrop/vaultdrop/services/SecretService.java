package com.vaultdrop.vaultdrop.services;

import com.vaultdrop.vaultdrop.exception.EncryptionException;
import com.vaultdrop.vaultdrop.exception.InvalidSecretException;
import com.vaultdrop.vaultdrop.exception.SecretAlreadyViewedException;
import com.vaultdrop.vaultdrop.exception.SecretNotFoundException;
import com.vaultdrop.vaultdrop.model.entity.Secrets;
import com.vaultdrop.vaultdrop.repo.SecretRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.beans.Transient;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@Slf4j
@RequiredArgsConstructor
public class SecretService {

    private final SecretRepository secretRepository;
    private final EncryptionService encryptionService;
    private final SecureRandom secureRandom=new SecureRandom();
    private final CleanupServices cleanupServices;

    @Transactional
    public String createSecret(String plaintext,int expiryHours){
        if (plaintext==null ||plaintext.trim().isEmpty()){
            throw new InvalidSecretException("Secret Content cannot be empty");
        }

        if (expiryHours<1 || expiryHours>168){
            throw new InvalidSecretException(String.format("Expiry Hours must be between 1 and 168:got %d",expiryHours));
        }

        if (plaintext.length()>10000){
            throw new InvalidSecretException(String.format("Secret Content cannot be longer than 10000 characters:got %d",plaintext.length()));
        }

        try{
            var encrypted =encryptionService.encrypt(plaintext);
            String secretKey = generateKey();

            Secrets secrets = new Secrets();
            secrets.setSecretKey(secretKey);
            secrets.setExpiresAt(LocalDateTime.now().plusHours(expiryHours));
            secrets.setEncryptedData(encrypted.ciphertext());
            secrets.setViewed(false);
            secrets.setIv(encrypted.iv());

            secretRepository.save(secrets);

            return secretKey;


        } catch (Exception e) {
            throw new EncryptionException("Secret Creation Failed",e);
        }
    }

    @Transactional
    public String getContent(String secretKey){
        Secrets secrets = secretRepository.findBySecretKey(secretKey).orElseThrow(()->new SecretNotFoundException(secretKey));

        cleanupServices.checkAndDeleteIfSecretExpired(secrets);

        if (secrets.isViewed()){
            throw new SecretAlreadyViewedException(secretKey);
        }

        secrets.setViewed(true);
        secretRepository.save(secrets);

        try {
            String decrypted = encryptionService.decrypt(secrets.getEncryptedData(),secrets.getIv());
            return decrypted;

        } catch (Exception e) {
            throw new EncryptionException("Failed to Decrypt Secret",e);
        }

    }
 // Generates a secure random 32-byte (256-bit) key
// SecureRandom fills the byte array with unpredictable values
// This is commonly used for cryptographic keys to ensure security
    private String generateKey(){
        byte[] keyBytes = new byte[32];
        secureRandom.nextBytes(keyBytes);

//        getUrlEncoder make secret compatible for URL without add /+=
        return Base64.getUrlEncoder().withoutPadding().encodeToString(keyBytes);
    }
}

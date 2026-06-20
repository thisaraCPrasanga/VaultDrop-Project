package com.vaultdrop.vaultdrop.services;

import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

@Service  // Tells Spring: "This is a service component"
public class EncryptionService {

    // ============================================
    // CONSTANTS
    // ============================================

    // ALGORITHM: AES with GCM mode, no padding
    private static final String ALGORITHM = "AES/GCM/NoPadding";

    // GCM_TAG_LENGTH: Authentication tag size (128 bits = very secure)
    private static final int GCM_TAG_LENGTH = 128;

    // GCM_IV_LENGTH: IV size (12 bytes = 96 bits, standard for GCM)
    private static final int GCM_IV_LENGTH = 12;

    // ENCRYPTION_KEY: Secret key for encryption (32 bytes = 256 bits)
    // In production, move this to environment variables!
    private static final String ENCRYPTION_KEY = "01234567890123456789012345678901";

    // ============================================
    // FIELDS
    // ============================================

    private final SecretKey key;
    private final SecureRandom secureRandom;

    // ============================================
    // CONSTRUCTOR
    // ============================================

    public EncryptionService() {
        // Convert the string key to bytes
        byte[] keyBytes = ENCRYPTION_KEY.getBytes();

        // Create a SecretKey object from bytes
        // Algorithm "AES" means we're using AES encryption
        this.key = new SecretKeySpec(keyBytes, 0, keyBytes.length, "AES");

        // SecureRandom generates cryptographically random numbers
        this.secureRandom = new SecureRandom();
    }

    // ============================================
    // PUBLIC METHODS
    // ============================================

    /**
     * Encrypts plaintext using AES-GCM
     *
     * @param plaintext The secret to encrypt (normal text)
     * @return EncryptedData object containing ciphertext and IV
     * @throws Exception if encryption fails
     */
    public EncryptedData encrypt(String plaintext) throws Exception {
        // Step 1: Generate a random IV
        byte[] iv = new byte[GCM_IV_LENGTH];
        secureRandom.nextBytes(iv);

        // Step 2: Initialize the cipher for encryption
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        // Step 3: Encrypt the plaintext
        byte[] ciphertext = cipher.doFinal(plaintext.getBytes());

        // Step 4: Convert to Base64 for safe storage
        String ciphertextBase64 = Base64.getEncoder().encodeToString(ciphertext);
        String ivBase64 = Base64.getEncoder().encodeToString(iv);

        // Step 5: Return both values
        return new EncryptedData(ciphertextBase64, ivBase64);
    }

    /**
     * Decrypts ciphertext using AES-GCM
     *
     * @param ciphertextBase64 The encrypted text (in Base64)
     * @param ivBase64 The IV used for encryption (in Base64)
     * @return Original plaintext
     * @throws Exception if decryption fails (wrong key, tampered data)
     */
    public String decrypt(String ciphertextBase64, String ivBase64) throws Exception {
        // Step 1: Convert from Base64 back to bytes
        byte[] iv = Base64.getDecoder().decode(ivBase64);
        byte[] ciphertext = Base64.getDecoder().decode(ciphertextBase64);

        // Step 2: Initialize the cipher for decryption
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        // Step 3: Decrypt the ciphertext
        byte[] plaintext = cipher.doFinal(ciphertext);

        // Step 4: Convert bytes back to string
        return new String(plaintext);
    }

    // ============================================
    // INNER CLASS
    // ============================================

    /**
     * Record to hold both ciphertext and IV together
     * Records are immutable data holders (Java 16+)
     */
    public record EncryptedData(String ciphertext, String iv) {}
}
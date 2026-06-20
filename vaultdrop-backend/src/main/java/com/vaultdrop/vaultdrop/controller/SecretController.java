package com.vaultdrop.vaultdrop.controller;

import com.vaultdrop.vaultdrop.model.dto.CreateSecretRequestDTO;
import com.vaultdrop.vaultdrop.model.dto.CreateSecretResponse;
import com.vaultdrop.vaultdrop.model.dto.GetSecretResponse;
import com.vaultdrop.vaultdrop.services.SecretService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin
public class SecretController {

    private final SecretService secretService;

    @PostMapping("/secrets")
    public ResponseEntity<CreateSecretResponse> createSecret(@Valid @RequestBody CreateSecretRequestDTO createSecretRequestDTO){
        String secretKey = secretService.createSecret(createSecretRequestDTO.getContent(),createSecretRequestDTO.getExpiryHours());
        String link = "http://localhost:8080/api/secrets/" + secretKey;

        return ResponseEntity.created(URI.create(link)).body(new CreateSecretResponse(secretKey,link));
    }

    @GetMapping("/secrets/{key}")
    public ResponseEntity<GetSecretResponse> getSecret(@PathVariable String key) {

        // Retrieve the secret (throws exceptions if not found, expired, or viewed)
        String content = secretService.getContent(key);

        // Return 200 OK with Cache-Control header to prevent caching
        return ResponseEntity
                .ok()
                .header("Cache-Control", "no-store, no-cache, must-revalidate, private")
                .body(new GetSecretResponse(content));
    }

}
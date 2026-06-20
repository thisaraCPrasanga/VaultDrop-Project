package com.vaultdrop.vaultdrop.controller;

import com.vaultdrop.vaultdrop.model.dto.AuthResponseDTO;
import com.vaultdrop.vaultdrop.model.dto.LoginRequestDTO;
import com.vaultdrop.vaultdrop.model.dto.RegisterRequestDTO;
import com.vaultdrop.vaultdrop.services.AuthService;
import com.vaultdrop.vaultdrop.services.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String>register(@Valid @RequestBody RegisterRequestDTO registerRequestDTO){

        log.info(registerRequestDTO.toString());
        String registerUser= authService.register(registerRequestDTO);
        return ResponseEntity.ok(registerUser);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequestDTO){
        log.info(loginRequestDTO.toString());
        AuthResponseDTO authResponseDTO = authService.login(loginRequestDTO);
        return ResponseEntity.ok(authResponseDTO);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh (@RequestHeader("Authorization") String refreshTokenData){
        log.info(refreshTokenData);
        String refreshToken = refreshTokenData.substring(7);
        AuthResponseDTO responseDTO=authService.refreshAccessToken(refreshToken);
        return ResponseEntity.ok(responseDTO);

    }

    @GetMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String refreshToken){
        log.info(refreshToken);
        authService.logout(refreshToken);
        return ResponseEntity.ok("Logged out successfully");

    }



}

package com.vaultdrop.vaultdrop.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponseDTO {
    private String accessToken;
    private String username;
    private String refreshToken;
    private long expiresIn;
}

package com.vaultdrop.vaultdrop.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateSecretResponse {

    private String secretKey;
    private String link;

}

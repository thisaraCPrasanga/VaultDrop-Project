package com.vaultdrop.vaultdrop.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetSecretResponse {

    private String content;
}

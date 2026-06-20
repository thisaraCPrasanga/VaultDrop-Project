package com.vaultdrop.vaultdrop.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateSecretRequestDTO {

    @NotBlank(message = "Secret content cannot be blank")
    @Size(max = 10000,message = "Secret content must not exceed 10000 characters")
    private String content;

    @Min(value = 1,message = "Expiry hours must be at least 1")
    @Max(value = 168,message = "Expiry hours must not exceed 168 (7 days)")
    private int expiryHours;


}

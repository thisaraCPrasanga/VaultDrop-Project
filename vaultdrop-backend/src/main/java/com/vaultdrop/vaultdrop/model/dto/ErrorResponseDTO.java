package com.vaultdrop.vaultdrop.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ErrorResponseDTO {

    private LocalDateTime timestamp;
    private String message;
    private int status;
    private String errorCode;      // For programmatic handling (e.g., "SECRET_NOT_FOUND")
    private String error;           // For human reading (e.g., "Not Found")
    private String path;            // Which URL caused the error
    private String method;          // HTTP method (GET, POST, etc.)
    private Map<String, String> validationErrors;   // For field-specific validation errors
}

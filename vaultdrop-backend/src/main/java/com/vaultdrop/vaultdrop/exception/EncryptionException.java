package com.vaultdrop.vaultdrop.exception;

import org.springframework.http.HttpStatus;

public class EncryptionException extends SecretServiceException{

    public EncryptionException(String message,Throwable cause){
        super(String.format("Encryption operation failed: %s",message),
                "ENCRYPTION_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR,
                cause);
    }

}

package com.vaultdrop.vaultdrop.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class SecretNotFoundException extends SecretServiceException{

    private final String secretKey;

    public SecretNotFoundException(String secretKey){
        super(String.format("Secret with key '%s' does not exist",secretKey),
                "SECRET_NOT_FOUND", HttpStatus.NOT_FOUND);

        this.secretKey=secretKey;

    }

}

package com.vaultdrop.vaultdrop.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class InvalidSecretException extends SecretServiceException{

    private final String reason;

    public InvalidSecretException(String message){
        super(String.format("Invalid secret key: %s", message),
                "INVALID_SECRET_KEY", HttpStatus.BAD_REQUEST);
        this.reason = message;
    }


}

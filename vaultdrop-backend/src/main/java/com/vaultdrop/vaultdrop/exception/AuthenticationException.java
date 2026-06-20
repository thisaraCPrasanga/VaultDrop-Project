package com.vaultdrop.vaultdrop.exception;

import org.springframework.http.HttpStatus;

public class AuthenticationException extends SecretServiceException{

    public AuthenticationException(String message){
        super(message,"AUTHENTICATION_FAILED", HttpStatus.UNAUTHORIZED);
    }
}

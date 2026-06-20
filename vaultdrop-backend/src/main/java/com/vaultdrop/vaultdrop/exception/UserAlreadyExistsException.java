package com.vaultdrop.vaultdrop.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class UserAlreadyExistsException extends SecretServiceException{

    public UserAlreadyExistsException(String message){
        super(message,"USER_ALREADY_EXISTS",HttpStatus.CONFLICT);
    }
}

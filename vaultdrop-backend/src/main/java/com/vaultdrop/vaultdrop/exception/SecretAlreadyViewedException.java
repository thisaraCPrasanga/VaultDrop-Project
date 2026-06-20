package com.vaultdrop.vaultdrop.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;

@Getter
public class SecretAlreadyViewedException extends SecretServiceException{

    private final String secretKey;

    public SecretAlreadyViewedException(String secretKey){
        super(String.format("Secret already viewed: '%s' and cannot access again",secretKey),
                "SECRET_ALREADY_VIEWED", HttpStatus.GONE);
        this.secretKey = secretKey;
    }

}

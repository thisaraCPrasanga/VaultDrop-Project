package com.vaultdrop.vaultdrop.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Getter
public class SecretExpiredException extends SecretServiceException{

    private final String secretKey;
    private final LocalDateTime expiredAt;

    public SecretExpiredException(String secretKey, LocalDateTime expiredAt){
        super(String.format("Secret '%s' expired at %s",secretKey,expiredAt),
                "SECRET_EXPIRED", HttpStatus.GONE);
        this.secretKey = secretKey;
        this.expiredAt=expiredAt;
    }

}

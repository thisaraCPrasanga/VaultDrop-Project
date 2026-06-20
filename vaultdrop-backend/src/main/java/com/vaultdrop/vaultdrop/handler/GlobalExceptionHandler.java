package com.vaultdrop.vaultdrop.handler;

import com.vaultdrop.vaultdrop.exception.SecretServiceException;
import com.vaultdrop.vaultdrop.model.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.View;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j  //Lombok annotation for logging
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final View error;

    public GlobalExceptionHandler(View error) {
        this.error = error;
    }

    @ExceptionHandler(SecretServiceException.class)
    public ResponseEntity<ErrorResponseDTO> handleSecretServiceException(SecretServiceException ex,HttpServletRequest request){

        HttpStatus status = mapToHttpStatus(ex.getErrorCode());

        ErrorResponseDTO errorResponseDTO = ErrorResponseDTO.builder()
                .error(status.getReasonPhrase())
                .path(request.getRequestURI())
                .method(request.getMethod())
                .status(status.value())
                .timestamp(LocalDateTime.now())
                .message(ex.getMessage())
                .errorCode(ex.getErrorCode())
                .build();

        return ResponseEntity.status(status).body(errorResponseDTO);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(
            Exception ex,HttpServletRequest request
    ){

        ex.printStackTrace(); // temporary

        log.error("Unexpected error", ex);

        ErrorResponseDTO errorResponseDTO = ErrorResponseDTO.builder()
                .error("Internal Server Error")
                .message("Something Went Wrong")
                .path(request.getRequestURI())
                .method(request.getMethod())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .timestamp(LocalDateTime.now())
                .errorCode("INTERNAL_SERVER_ERROR")
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponseDTO);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex,HttpServletRequest request){

        Map<String,String> fieldErrors= new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach((error)->{
            fieldErrors.put(error.getField(),
                    error.getDefaultMessage());
        });

        ErrorResponseDTO errorResponseDTO = ErrorResponseDTO.builder()
                .error("Validation Error")
                .method(request.getRequestURI())
                .message("Invalid input. Please check the validationErrors field for details.")
                .errorCode("VALIDATION_FAILED")
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .method(request.getMethod())
                .validationErrors(fieldErrors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponseDTO);
    }


    private HttpStatus mapToHttpStatus(String errorCode){

        return switch (errorCode){
            case "SECRET_NOT_FOUND" ->HttpStatus.NOT_FOUND;
            case "SECRET_EXPIRED" , "SECRET_ALREADY_VIEWED" ->HttpStatus.GONE;
            case "INVALID_SECRET_KEY" ->HttpStatus.BAD_REQUEST;
            case "ENCRYPTION_ERROR" ->HttpStatus.INTERNAL_SERVER_ERROR;
            case "USER_ALREADY_EXISTS"->HttpStatus.CONFLICT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }


}

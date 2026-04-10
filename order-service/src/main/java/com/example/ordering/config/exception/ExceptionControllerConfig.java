package com.example.ordering.config.exception;

import com.example.ordering.exception.StateMachineException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import static org.springframework.http.HttpStatus.*;

@Configuration
@Slf4j
@ControllerAdvice
public class ExceptionControllerConfig {

    @ExceptionHandler(exception = EntityNotFoundException.class)
    public ResponseEntity<ErrorDetails> handleNotFoundUrlException(EntityNotFoundException e, WebRequest request) {
        log.error("Not fount entity {} from request {}", e.getMessage(), request.getDescription(false));
        ErrorDetails errorDetails = ErrorDetails.build(NOT_FOUND, e, request);
        return ResponseEntity.status(NOT_FOUND).body(errorDetails);
    }

    @ExceptionHandler(exception = {
            StateMachineException.class,
            RuntimeException.class
    })
    public ResponseEntity<ErrorDetails> handleNotFoundUrlException(RuntimeException e, WebRequest request) {
        log.error("Runtime exception {} from request {}", e.getMessage(), request.getDescription(false));
        ErrorDetails errorDetails = ErrorDetails.build(BAD_REQUEST, e, request);
        return ResponseEntity.status(BAD_REQUEST).body(errorDetails);
    }

    @ExceptionHandler(exception = Exception.class)
    public ResponseEntity<ErrorDetails> handleNotFoundUrlException(Exception e, WebRequest request) {
        log.error("Server exception {} from request {}", e.getMessage(), request.getDescription(false));
        ErrorDetails errorDetails = ErrorDetails.build(INTERNAL_SERVER_ERROR, e, request);
        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(errorDetails);
    }

}

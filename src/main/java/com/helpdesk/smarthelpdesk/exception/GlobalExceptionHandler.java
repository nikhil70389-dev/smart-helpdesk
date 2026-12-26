package com.helpdesk.smarthelpdesk.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// this class handles the exceptions globally for other REST controller. @RestControllerAdvice marks this class to tell spring about global exception handling
// @ExceptionalHandler marks the exception which is to be handled by this method. here MethodArgumentNotValidException is being handled by below method and custom response can be sent as well.

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> validationError(MethodArgumentNotValidException methodArgumentNotValidException){
        return ResponseEntity.badRequest().body("Validation failed");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> emailRegisteredError(IllegalArgumentException illegalArgumentException){
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already registered");
    }

}

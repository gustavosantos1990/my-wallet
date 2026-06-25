package com.ebanx.mywallet.controller;

import com.ebanx.mywallet.exception.AccountNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Integer> handleAccountNotFoundException() {
        return ResponseEntity.status(NOT_FOUND).body(0);
    }

}

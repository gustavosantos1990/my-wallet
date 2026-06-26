package com.ebanx.mywallet.controller;

import com.ebanx.mywallet.exception.AccountNotFoundException;
import com.ebanx.mywallet.exception.NoBalanceEnoughException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.PRECONDITION_FAILED;

/**
 * The REST controller advice. Helps to format response
 * according to exception cases.
 */
@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Integer> handleAccountNotFoundException() {
        return ResponseEntity.status(NOT_FOUND).body(0);
    }

    @ExceptionHandler(NoBalanceEnoughException.class)
    public ResponseEntity<Integer> handleNoBalanceEnoughException() {
        return ResponseEntity.status(PRECONDITION_FAILED).body(0);
    }

}

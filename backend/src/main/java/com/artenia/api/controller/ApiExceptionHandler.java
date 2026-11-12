package com.artenia.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {

        HttpStatus estado = "Credenciales incorrectas".equals(ex.getMessage())
            ? HttpStatus.UNAUTHORIZED
            : HttpStatus.BAD_REQUEST;

        return ResponseEntity.status(estado)
            .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> manejarValidacion(
            MethodArgumentNotValidException ex) {

        return ResponseEntity.badRequest()
            .body(Map.of("error", "Los datos enviados no son válidos"));
    }
}
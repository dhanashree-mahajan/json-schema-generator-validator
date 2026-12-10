
package com.example.jsonschemaservice.web.exception;

import com.example.jsonschemaservice.model.exception.SchemaNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SchemaNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleSchemaNotFound(
            SchemaNotFoundException exception) {

        Map<String, String> errorResponse = Map.of(
                "status", "404",
                "message", exception.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorResponse);
    }
}

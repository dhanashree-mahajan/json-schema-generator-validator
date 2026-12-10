
package com.example.jsonschemaservice.web.exception;

import com.example.jsonschemaservice.model.exception.SchemaNotFoundException;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler =
            new GlobalExceptionHandler();

    @Test
    void shouldReturnNotFoundResponse() {

        SchemaNotFoundException exception =
                new SchemaNotFoundException(
                        "Schema not found with id: 99"
                );

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleSchemaNotFound(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(
                "404",
                response.getBody().get("status")
        );

        assertEquals(
                "Schema not found with id: 99",
                response.getBody().get("message")
        );
    }
}

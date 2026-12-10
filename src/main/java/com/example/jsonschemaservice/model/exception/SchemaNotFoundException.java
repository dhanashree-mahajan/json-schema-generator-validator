
package com.example.jsonschemaservice.model.exception;

public class SchemaNotFoundException extends RuntimeException {

    public SchemaNotFoundException(String message) {
        super(message);
    }
}

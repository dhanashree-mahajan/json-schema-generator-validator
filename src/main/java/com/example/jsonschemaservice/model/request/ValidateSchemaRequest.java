package com.example.jsonschemaservice.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ValidateSchemaRequest {

    @NotNull(message = "Sample JSON cannot be null")
    private Object sampleJson;
}
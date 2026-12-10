
package com.example.jsonschemaservice.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GenerateSchemaRequest {

    @NotBlank(message = "Schema name cannot be empty")
    private String name;

    @NotNull(message = "Sample JSON cannot be null")
    private Object sampleJson;
}

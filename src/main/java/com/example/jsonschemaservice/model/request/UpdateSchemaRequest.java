
package com.example.jsonschemaservice.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateSchemaRequest {

    @NotBlank(message = "Schema name cannot be empty")
    private String name;
}

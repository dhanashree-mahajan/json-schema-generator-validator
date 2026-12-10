package com.example.jsonschemaservice.model.response;

import lombok.Data;
import java.util.List;

@Data
public class ValidateSchemaResponse {

    private boolean valid;

    private List<String> errors;
}
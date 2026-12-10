package com.example.jsonschemaservice.model.response;

import lombok.Data;

@Data
public class GenerateSchemaResponse {

    private Long id;

    private String name;

    private String schema;
}
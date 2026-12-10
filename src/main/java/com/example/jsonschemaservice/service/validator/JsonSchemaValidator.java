package com.example.jsonschemaservice.service.validator;

import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JsonSchemaValidator {

    public List<String> validate(String schemaJson, String sampleJson) {

        SchemaRegistry schemaRegistry =
                SchemaRegistry.withDefaultDialect(
                        SpecificationVersion.DRAFT_2020_12
                );

        Schema schema = schemaRegistry.getSchema(
                schemaJson,
                InputFormat.JSON
        );

        return schema.validate(
                        sampleJson,
                        InputFormat.JSON
                ).stream()
                .map(error -> error.getInstanceLocation()
                        + ": " + error.getMessage())
                .toList();
    }
}
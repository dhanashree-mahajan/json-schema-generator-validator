
package com.example.jsonschemaservice.service.validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonSchemaValidatorTest {

    private JsonSchemaValidator jsonSchemaValidator;

    private final String schemaJson = """
            {
                "$schema": "https://json-schema.org/draft/2020-12/schema",
                "type": "object",
                "properties": {
                    "id": {"type": "integer"},
                    "name": {"type": "string"}
                },
                "required": ["id", "name"]
            }
            """;

    @BeforeEach
    void setUp() {
        jsonSchemaValidator = new JsonSchemaValidator();
    }

    @Test
    void shouldReturnEmptyErrorsForValidJson() {

        String sampleJson = """
                {
                    "id": 101,
                    "name": "Rahul"
                }
                """;

        List<String> errors =
                jsonSchemaValidator.validate(schemaJson, sampleJson);

        assertTrue(errors.isEmpty());
    }

    @Test
    void shouldReturnErrorsForInvalidJson() {

        String sampleJson = """
                {
                    "id": "ABC",
                    "name": "Rahul"
                }
                """;

        List<String> errors =
                jsonSchemaValidator.validate(schemaJson, sampleJson);

        assertFalse(errors.isEmpty());
    }

    @Test
    void shouldReturnErrorsForMissingRequiredField() {

        String sampleJson = """
                {
                    "id": 101
                }
                """;

        List<String> errors =
                jsonSchemaValidator.validate(schemaJson, sampleJson);

        assertFalse(errors.isEmpty());
    }

    @Test
    void shouldReturnErrorsWhenRootTypeIsIncorrect() {

        String sampleJson = """
            "Employee"
            """;

        List<String> errors =
                jsonSchemaValidator.validate(schemaJson, sampleJson);

        assertFalse(errors.isEmpty());
    }

    @Test
    void shouldReturnErrorsWhenIntegerFieldContainsDecimal() {

        String sampleJson = """
            {
                "id": 101.5,
                "name": "Rahul"
            }
            """;

        List<String> errors =
                jsonSchemaValidator.validate(schemaJson, sampleJson);

        assertFalse(errors.isEmpty());
    }

    @Test
    void shouldAcceptAdditionalProperties() {

        String sampleJson = """
            {
                "id": 101,
                "name": "Rahul",
                "department": "IT"
            }
            """;

        List<String> errors =
                jsonSchemaValidator.validate(schemaJson, sampleJson);

        assertTrue(errors.isEmpty());
    }

}

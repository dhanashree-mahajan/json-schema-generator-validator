
package com.example.jsonschemaservice.service.generator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class JsonSchemaGeneratorTest {

    private JsonSchemaGenerator jsonSchemaGenerator;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = JsonMapper.builder().build();
        jsonSchemaGenerator = new JsonSchemaGenerator(objectMapper);
    }

    @Test
    void shouldGenerateSchemaForSimpleObject() {

        JsonNode sampleJson = objectMapper.readTree("""
                {
                    "id": 101,
                    "name": "Rahul",
                    "active": true
                }
                """);

        JsonNode schema =
                jsonSchemaGenerator.generateSchema(sampleJson);

        assertEquals("object", schema.get("type").asString());
        assertEquals("integer",
                schema.get("properties").get("id").get("type").asString());
        assertEquals("string",
                schema.get("properties").get("name").get("type").asString());
        assertEquals("boolean",
                schema.get("properties").get("active").get("type").asString());
    }

    @Test
    void shouldGenerateSchemaForMixedTypeArray() {

        JsonNode sampleJson = objectMapper.readTree("""
                {
                    "values": [10, "hello", true]
                }
                """);

        JsonNode schema =
                jsonSchemaGenerator.generateSchema(sampleJson);

        JsonNode oneOf = schema.get("properties")
                .get("values").get("items").get("oneOf");

        assertNotNull(oneOf);
        assertEquals(3, oneOf.size());
    }

    @Test
    void shouldGenerateSchemaForEmptyArray() {

        JsonNode sampleJson = objectMapper.readTree("""
                {
                    "values": []
                }
                """);

        JsonNode schema =
                jsonSchemaGenerator.generateSchema(sampleJson);

        JsonNode items = schema.get("properties")
                .get("values").get("items");

        assertNotNull(items);
        assertEquals(0, items.size());
    }

    @Test
    void shouldGenerateSchemaForNestedObject() {

        JsonNode sampleJson = objectMapper.readTree("""
                {
                    "name": "Rahul",
                    "address": {
                        "city": "Pune",
                        "pincode": 411001
                    }
                }
                """);

        JsonNode schema =
                jsonSchemaGenerator.generateSchema(sampleJson);

        JsonNode addressSchema =
                schema.get("properties").get("address");

        assertEquals("object", addressSchema.get("type").asString());
        assertEquals("string",
                addressSchema.get("properties").get("city").get("type").asString());
        assertEquals("integer",
                addressSchema.get("properties").get("pincode").get("type").asString());
    }

    @Test
    void shouldGenerateSchemaForArrayOfDifferentObjects() {

        JsonNode sampleJson = objectMapper.readTree("""
                {
                    "items": [
                        {"id": 1},
                        {"name": "Rahul"}
                    ]
                }
                """);

        JsonNode schema =
                jsonSchemaGenerator.generateSchema(sampleJson);

        JsonNode oneOf = schema.get("properties")
                .get("items").get("items").get("oneOf");

        assertNotNull(oneOf);
        assertEquals(2, oneOf.size());
        assertEquals("object", oneOf.get(0).get("type").asString());
        assertEquals("object", oneOf.get(1).get("type").asString());
    }

    @Test
    void shouldGenerateSchemaForDecimalNumber() {

        JsonNode sampleJson = objectMapper.readTree("""
                {
                    "price": 99.50
                }
                """);

        JsonNode schema =
                jsonSchemaGenerator.generateSchema(sampleJson);

        assertEquals("number",
                schema.get("properties").get("price").get("type").asString());
    }

    @Test
    void shouldGenerateSchemaForNullValue() {

        JsonNode sampleJson = objectMapper.readTree("""
                {
                    "middleName": null
                }
                """);

        JsonNode schema =
                jsonSchemaGenerator.generateSchema(sampleJson);

        assertEquals("null",
                schema.get("properties").get("middleName").get("type").asString());
    }
}

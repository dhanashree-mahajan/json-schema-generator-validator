
package com.example.jsonschemaservice.service.generator;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class JsonSchemaGenerator {

    private final ObjectMapper objectMapper;

    public JsonNode generateSchema(JsonNode sampleJson) {

        ObjectNode schema = objectMapper.createObjectNode();

        schema.put(
                "$schema",
                "https://json-schema.org/draft/2020-12/schema"
        );

        buildSchema(sampleJson, schema);

        return schema;
    }

    private void buildSchema(JsonNode sampleJson, ObjectNode schema) {

        // Object handling
        if (sampleJson.isObject()) {

            schema.put("type", "object");

            ObjectNode properties = schema.putObject("properties");
            ArrayNode required = schema.putArray("required");

            sampleJson.properties().forEach(entry -> {

                String fieldName = entry.getKey();
                JsonNode fieldValue = entry.getValue();

                ObjectNode fieldSchema =
                        properties.putObject(fieldName);

                buildSchema(fieldValue, fieldSchema);

                required.add(fieldName);
            });

        }

        // Array handling
        else if (sampleJson.isArray()) {

            schema.put("type", "array");

            // Empty array
            if (sampleJson.isEmpty()) {

                schema.set(
                        "items",
                        objectMapper.createObjectNode()
                );

            } else {

                ArrayNode uniqueSchemas =
                        objectMapper.createArrayNode();

                Set<String> seenSchemas =
                        new LinkedHashSet<>();

                // Process every array element
                for (JsonNode item : sampleJson) {

                    ObjectNode itemSchema =
                            objectMapper.createObjectNode();

                    buildSchema(item, itemSchema);

                    String schemaString =
                            objectMapper.writeValueAsString(itemSchema);

                    // Avoid duplicate schemas
                    if (seenSchemas.add(schemaString)) {
                        uniqueSchemas.add(itemSchema);
                    }
                }

                // Only one unique schema
                if (uniqueSchemas.size() == 1) {

                    schema.set(
                            "items",
                            uniqueSchemas.get(0)
                    );

                }

                // Multiple different schemas
                else {

                    ObjectNode itemsSchema =
                            schema.putObject("items");

                    itemsSchema.set(
                            "oneOf",
                            uniqueSchemas
                    );
                }
            }
        }

        // String handling
        else if (sampleJson.isString()) {

            schema.put("type", "string");

        }

        // Integer handling
        else if (sampleJson.isIntegralNumber()) {

            schema.put("type", "integer");

        }

        // Decimal handling
        else if (sampleJson.isNumber()) {

            schema.put("type", "number");

        }

        // Boolean handling
        else if (sampleJson.isBoolean()) {

            schema.put("type", "boolean");

        }

        // Null handling
        else if (sampleJson.isNull()) {

            schema.put("type", "null");

        }
    }
}

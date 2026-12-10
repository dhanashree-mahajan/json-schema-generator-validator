
package com.example.jsonschemaservice.service.mapper;

import com.example.jsonschemaservice.data.entities.JsonSchemaEntity;
import com.example.jsonschemaservice.model.response.GenerateSchemaResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonSchemaMapperTest {

    private JsonSchemaMapper jsonSchemaMapper;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = JsonMapper.builder().build();
        jsonSchemaMapper = new JsonSchemaMapper(objectMapper);
    }

    @Test
    void shouldConvertEntityToResponse() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);
        entity.setName("Employee");
        entity.setSchemaJson("{\"type\":\"object\"}");
        entity.setCreatedAt(LocalDateTime.now());

        GenerateSchemaResponse response =
                jsonSchemaMapper.toResponse(entity);

        assertEquals(1L, response.getId());
        assertEquals("Employee", response.getName());
        assertEquals("{\"type\":\"object\"}", response.getSchema());
    }

    @Test
    void shouldConvertEntityListToResponseList() {

        JsonSchemaEntity entity1 = new JsonSchemaEntity();
        entity1.setId(1L);
        entity1.setName("Employee");

        JsonSchemaEntity entity2 = new JsonSchemaEntity();
        entity2.setId(2L);
        entity2.setName("Student");

        List<GenerateSchemaResponse> responses =
                jsonSchemaMapper.toResponseList(
                        List.of(entity1, entity2)
                );

        assertEquals(2, responses.size());
        assertEquals("Employee", responses.get(0).getName());
        assertEquals("Student", responses.get(1).getName());
    }

    @Test
    void shouldConvertEntityPageToResponsePage() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);
        entity.setName("Employee");

        Page<JsonSchemaEntity> entityPage =
                new PageImpl<>(
                        List.of(entity),
                        PageRequest.of(0, 5),
                        1
                );

        Page<GenerateSchemaResponse> responsePage =
                jsonSchemaMapper.toResponsePage(entityPage);

        assertEquals(1, responsePage.getTotalElements());
        assertEquals(
                "Employee",
                responsePage.getContent().get(0).getName()
        );
    }

    @Test
    void shouldConvertSchemaToEntity() {

        JsonNode schema = objectMapper.readTree("""
                {
                    "type": "object",
                    "properties": {
                        "id": {
                            "type": "integer"
                        }
                    }
                }
                """);

        JsonSchemaEntity entity =
                jsonSchemaMapper.toEntity("Employee", schema);

        assertNotNull(entity);
        assertEquals("Employee", entity.getName());
        assertNotNull(entity.getSchemaJson());
        assertNotNull(entity.getCreatedAt());

        assertTrue(
                entity.getSchemaJson().contains("\"type\":\"object\"")
        );
    }
}

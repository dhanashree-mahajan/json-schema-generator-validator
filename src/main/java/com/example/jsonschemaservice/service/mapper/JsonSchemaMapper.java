
package com.example.jsonschemaservice.service.mapper;

import com.example.jsonschemaservice.data.entities.JsonSchemaEntity;
import com.example.jsonschemaservice.model.response.GenerateSchemaResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JsonSchemaMapper {

    private final ObjectMapper objectMapper;

    public JsonSchemaEntity toEntity(String name, JsonNode schema) {

        JsonSchemaEntity entity = new JsonSchemaEntity();

        entity.setName(name);
        entity.setSchemaJson(objectMapper.writeValueAsString(schema));
        entity.setCreatedAt(LocalDateTime.now());

        return entity;
    }

    public GenerateSchemaResponse toResponse(JsonSchemaEntity entity) {

        GenerateSchemaResponse response = new GenerateSchemaResponse();

        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setSchema(entity.getSchemaJson());

        return response;
    }

    public List<GenerateSchemaResponse> toResponseList(
            List<JsonSchemaEntity> entities) {

        return entities.stream()
                .map(this::toResponse)
                .toList();
    }

    public Page<GenerateSchemaResponse> toResponsePage(
            Page<JsonSchemaEntity> entities) {

        return entities.map(this::toResponse);
    }

}

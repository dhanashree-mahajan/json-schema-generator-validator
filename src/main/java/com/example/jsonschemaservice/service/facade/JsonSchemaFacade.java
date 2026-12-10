
package com.example.jsonschemaservice.service.facade;

import com.example.jsonschemaservice.data.entities.JsonSchemaEntity;
import com.example.jsonschemaservice.model.request.GenerateSchemaRequest;
import com.example.jsonschemaservice.model.response.GenerateSchemaResponse;
import com.example.jsonschemaservice.service.api.JsonSchemaService;
import com.example.jsonschemaservice.service.generator.JsonSchemaGenerator;
import com.example.jsonschemaservice.service.mapper.JsonSchemaMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.example.jsonschemaservice.model.response.ValidateSchemaResponse;
import java.util.ArrayList;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class JsonSchemaFacade {

    private final JsonSchemaGenerator jsonSchemaGenerator;
    private final JsonSchemaMapper jsonSchemaMapper;
    private final JsonSchemaService jsonSchemaService;
    private final ObjectMapper objectMapper;

    public GenerateSchemaResponse generateSchema(
            GenerateSchemaRequest request) {

        JsonNode sampleJson =
                objectMapper.valueToTree(request.getSampleJson());

        JsonNode generatedSchema =
                jsonSchemaGenerator.generateSchema(sampleJson);

        JsonSchemaEntity entity =
                jsonSchemaMapper.toEntity(
                        request.getName(),
                        generatedSchema
                );

        JsonSchemaEntity savedEntity =
                jsonSchemaService.save(entity);

        return jsonSchemaMapper.toResponse(savedEntity);
    }

    public GenerateSchemaResponse getSchemaById(Long id) {

        JsonSchemaEntity entity =
                jsonSchemaService.getById(id);

        return jsonSchemaMapper.toResponse(entity);
    }

    public List<GenerateSchemaResponse> getAllSchemas() {

        List<JsonSchemaEntity> entities =
                jsonSchemaService.getAllSchemas();

        return jsonSchemaMapper.toResponseList(entities);
    }

    public Page<GenerateSchemaResponse> getAllSchemas(Pageable pageable) {

        Page<JsonSchemaEntity> entities =
                jsonSchemaService.getAllSchemas(pageable);

        return jsonSchemaMapper.toResponsePage(entities);
    }
    public GenerateSchemaResponse updateSchemaName(Long id, String name) {

        JsonSchemaEntity updatedEntity =
                jsonSchemaService.updateName(id, name);

        return jsonSchemaMapper.toResponse(updatedEntity);
    }
    public void deleteSchema(Long id) {

        jsonSchemaService.deleteById(id);
    }
    public ValidateSchemaResponse validateSchema(
            Long id,
            Object sampleJson) {

        String json = objectMapper.writeValueAsString(sampleJson);

        List<String> errors =
                jsonSchemaService.validateSchema(id, json);

        ValidateSchemaResponse response =
                new ValidateSchemaResponse();

        response.setValid(errors.isEmpty());
        response.setErrors(errors);

        return response;
    }

}

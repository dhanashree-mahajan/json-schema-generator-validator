
package com.example.jsonschemaservice.service.api;

import com.example.jsonschemaservice.data.entities.JsonSchemaEntity;
import com.example.jsonschemaservice.data.repositories.JsonSchemaRepository;
import com.example.jsonschemaservice.model.exception.SchemaNotFoundException;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.example.jsonschemaservice.service.validator.JsonSchemaValidator;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JsonSchemaService {

    private final JsonSchemaRepository jsonSchemaRepository;
    private final JsonSchemaValidator jsonSchemaValidator;

    public JsonSchemaEntity save(JsonSchemaEntity entity) {
        return jsonSchemaRepository.save(entity);
    }

    public JsonSchemaEntity getById(Long id) {

        return jsonSchemaRepository.findById(id)
                .orElseThrow(() ->
                        new SchemaNotFoundException(
                                "Schema not found with id: " + id
                        )
                );
    }

    public List<JsonSchemaEntity> getAllSchemas() {
        return jsonSchemaRepository.findAll();
    }

    public Page<JsonSchemaEntity> getAllSchemas(Pageable pageable) {
        return jsonSchemaRepository.findAll(pageable);
    }
    public JsonSchemaEntity updateName(Long id, String name) {

        JsonSchemaEntity entity = getById(id);

        entity.setName(name);

        return jsonSchemaRepository.save(entity);
    }
    public void deleteById(Long id) {

        JsonSchemaEntity entity = getById(id);

        jsonSchemaRepository.delete(entity);
    }
    public List<String> validateSchema(Long id, String sampleJson) {

        JsonSchemaEntity entity = getById(id);

        return jsonSchemaValidator.validate(
                entity.getSchemaJson(),
                sampleJson
        );
    }
}


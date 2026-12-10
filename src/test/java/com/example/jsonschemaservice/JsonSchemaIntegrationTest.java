
package com.example.jsonschemaservice;

import com.example.jsonschemaservice.data.entities.JsonSchemaEntity;
import com.example.jsonschemaservice.data.repositories.JsonSchemaRepository;
import com.example.jsonschemaservice.model.request.GenerateSchemaRequest;
import com.example.jsonschemaservice.model.response.GenerateSchemaResponse;
import com.example.jsonschemaservice.model.response.ValidateSchemaResponse;
import com.example.jsonschemaservice.service.facade.JsonSchemaFacade;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class JsonSchemaIntegrationTest {

    @Autowired
    private JsonSchemaFacade facade;

    @Autowired
    private JsonSchemaRepository repository;

    private Long createSchema() {
        GenerateSchemaRequest request = new GenerateSchemaRequest();
        request.setName("Integration Test");
        request.setSampleJson(Map.of(
                "id", 101,
                "name", "Test User",
                "active", true
        ));

        return facade.generateSchema(request).getId();
    }

    @Test
    void shouldGenerateAndSaveSchema() {
        Long id = createSchema();

        JsonSchemaEntity entity = repository.findById(id).orElse(null);

        assertNotNull(entity);
        assertEquals("Integration Test", entity.getName());
        assertTrue(entity.getSchemaJson().contains("integer"));
    }

    @Test
    void shouldRetrieveSavedSchema() {
        Long id = createSchema();

        GenerateSchemaResponse response = facade.getSchemaById(id);

        assertEquals(id, response.getId());
        assertEquals("Integration Test", response.getName());
    }

    @Test
    void shouldUpdateSchemaName() {
        Long id = createSchema();

        GenerateSchemaResponse response =
                facade.updateSchemaName(id, "Updated Schema");

        assertEquals("Updated Schema", response.getName());
    }

    @Test
    void shouldValidateCorrectJson() {
        Long id = createSchema();

        ValidateSchemaResponse response = facade.validateSchema(
                id,
                Map.of("id", 101, "name", "Test User", "active", true)
        );

        assertTrue(response.isValid());
        assertTrue(response.getErrors().isEmpty());
    }

    @Test
    void shouldRejectInvalidJson() {
        Long id = createSchema();

        ValidateSchemaResponse response = facade.validateSchema(
                id,
                Map.of("id", "wrong", "name", "Test User", "active", true)
        );

        assertFalse(response.isValid());
        assertFalse(response.getErrors().isEmpty());
    }

    @Test
    void shouldDeleteSchema() {
        Long id = createSchema();

        facade.deleteSchema(id);

        assertFalse(repository.existsById(id));
    }
}

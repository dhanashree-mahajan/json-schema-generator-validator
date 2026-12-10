
package com.example.jsonschemaservice.service.api;

import com.example.jsonschemaservice.data.entities.JsonSchemaEntity;
import com.example.jsonschemaservice.data.repositories.JsonSchemaRepository;
import com.example.jsonschemaservice.model.exception.SchemaNotFoundException;
import com.example.jsonschemaservice.service.validator.JsonSchemaValidator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JsonSchemaServiceTest {

    @Mock
    private JsonSchemaRepository jsonSchemaRepository;

    @Mock
    private JsonSchemaValidator jsonSchemaValidator;

    @InjectMocks
    private JsonSchemaService jsonSchemaService;

    @Test
    void shouldSaveSchemaSuccessfully() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setName("Employee");
        entity.setSchemaJson("{\"type\":\"object\"}");

        when(jsonSchemaRepository.save(entity)).thenReturn(entity);

        JsonSchemaEntity result = jsonSchemaService.save(entity);

        assertNotNull(result);
        assertEquals("Employee", result.getName());

        verify(jsonSchemaRepository).save(entity);
    }

    @Test
    void shouldGetSchemaByIdSuccessfully() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);
        entity.setName("Employee");

        when(jsonSchemaRepository.findById(1L))
                .thenReturn(Optional.of(entity));

        JsonSchemaEntity result = jsonSchemaService.getById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Employee", result.getName());
    }

    @Test
    void shouldThrowExceptionWhenSchemaNotFound() {

        when(jsonSchemaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                SchemaNotFoundException.class,
                () -> jsonSchemaService.getById(99L)
        );
    }

    @Test
    void shouldUpdateSchemaNameSuccessfully() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);
        entity.setName("Old Name");

        when(jsonSchemaRepository.findById(1L))
                .thenReturn(Optional.of(entity));

        when(jsonSchemaRepository.save(entity))
                .thenReturn(entity);

        JsonSchemaEntity result =
                jsonSchemaService.updateName(1L, "New Name");

        assertEquals("New Name", result.getName());
        verify(jsonSchemaRepository).save(entity);
    }

    @Test
    void shouldDeleteSchemaSuccessfully() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);

        when(jsonSchemaRepository.findById(1L))
                .thenReturn(Optional.of(entity));

        jsonSchemaService.deleteById(1L);

        verify(jsonSchemaRepository).delete(entity);
    }

    @Test
    void shouldGetAllSchemasSuccessfully() {

        JsonSchemaEntity entity1 = new JsonSchemaEntity();
        entity1.setId(1L);
        entity1.setName("Employee");

        JsonSchemaEntity entity2 = new JsonSchemaEntity();
        entity2.setId(2L);
        entity2.setName("Student");

        when(jsonSchemaRepository.findAll())
                .thenReturn(List.of(entity1, entity2));

        List<JsonSchemaEntity> result =
                jsonSchemaService.getAllSchemas();

        assertEquals(2, result.size());
        assertEquals("Employee", result.get(0).getName());
        assertEquals("Student", result.get(1).getName());
    }

    @Test
    void shouldGetAllSchemasWithPagination() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);
        entity.setName("Employee");

        Page<JsonSchemaEntity> page =
                new PageImpl<>(
                        List.of(entity),
                        PageRequest.of(0, 5),
                        1
                );

        when(jsonSchemaRepository.findAll(any(PageRequest.class)))
                .thenReturn(page);

        Page<JsonSchemaEntity> result =
                jsonSchemaService.getAllSchemas(PageRequest.of(0, 5));

        assertEquals(1, result.getTotalElements());
        assertEquals("Employee", result.getContent().get(0).getName());
    }

    @Test
    void shouldValidateSchemaSuccessfully() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);
        entity.setSchemaJson("{\"type\":\"object\"}");

        String sampleJson = "{\"id\":101}";

        when(jsonSchemaRepository.findById(1L))
                .thenReturn(Optional.of(entity));

        when(jsonSchemaValidator.validate(
                entity.getSchemaJson(), sampleJson))
                .thenReturn(List.of());

        List<String> errors =
                jsonSchemaService.validateSchema(1L, sampleJson);

        assertTrue(errors.isEmpty());

        verify(jsonSchemaValidator)
                .validate(entity.getSchemaJson(), sampleJson);
    }

    @Test
    void shouldReturnErrorsForInvalidSchemaData() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);
        entity.setSchemaJson("{\"type\":\"object\"}");

        String sampleJson = "{\"id\":\"ABC\"}";

        List<String> expectedErrors =
                List.of("/id: string found, integer expected");

        when(jsonSchemaRepository.findById(1L))
                .thenReturn(Optional.of(entity));

        when(jsonSchemaValidator.validate(
                entity.getSchemaJson(), sampleJson))
                .thenReturn(expectedErrors);

        List<String> errors =
                jsonSchemaService.validateSchema(1L, sampleJson);

        assertFalse(errors.isEmpty());
        assertEquals(expectedErrors, errors);
    }

}

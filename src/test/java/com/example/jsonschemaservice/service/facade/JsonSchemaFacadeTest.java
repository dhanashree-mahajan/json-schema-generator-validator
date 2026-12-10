
package com.example.jsonschemaservice.service.facade;

import com.example.jsonschemaservice.data.entities.JsonSchemaEntity;
import com.example.jsonschemaservice.model.request.GenerateSchemaRequest;
import com.example.jsonschemaservice.model.response.GenerateSchemaResponse;
import com.example.jsonschemaservice.service.api.JsonSchemaService;
import com.example.jsonschemaservice.service.generator.JsonSchemaGenerator;
import com.example.jsonschemaservice.service.mapper.JsonSchemaMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.jsonschemaservice.model.response.ValidateSchemaResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class JsonSchemaFacadeTest {

    @Mock
    private JsonSchemaGenerator jsonSchemaGenerator;

    @Mock
    private JsonSchemaMapper jsonSchemaMapper;

    @Mock
    private JsonSchemaService jsonSchemaService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private JsonSchemaFacade jsonSchemaFacade;

    @Test
    void shouldGenerateSchemaSuccessfully() {

        GenerateSchemaRequest request = new GenerateSchemaRequest();
        request.setName("Employee");
        request.setSampleJson("{\"id\":101}");

        JsonNode sampleNode = mock(JsonNode.class);
        JsonNode generatedSchema = mock(JsonNode.class);

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setName("Employee");

        JsonSchemaEntity savedEntity = new JsonSchemaEntity();
        savedEntity.setId(1L);
        savedEntity.setName("Employee");

        GenerateSchemaResponse expectedResponse =
                new GenerateSchemaResponse();
        expectedResponse.setId(1L);
        expectedResponse.setName("Employee");

        when(objectMapper.valueToTree(request.getSampleJson()))
                .thenReturn(sampleNode);

        when(jsonSchemaGenerator.generateSchema(sampleNode))
                .thenReturn(generatedSchema);

        when(jsonSchemaMapper.toEntity("Employee", generatedSchema))
                .thenReturn(entity);

        when(jsonSchemaService.save(entity))
                .thenReturn(savedEntity);

        when(jsonSchemaMapper.toResponse(savedEntity))
                .thenReturn(expectedResponse);

        GenerateSchemaResponse result =
                jsonSchemaFacade.generateSchema(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Employee", result.getName());

        verify(jsonSchemaService).save(entity);
    }

    @Test
    void shouldGetSchemaByIdSuccessfully() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);
        entity.setName("Employee");

        GenerateSchemaResponse expectedResponse =
                new GenerateSchemaResponse();
        expectedResponse.setId(1L);
        expectedResponse.setName("Employee");

        when(jsonSchemaService.getById(1L))
                .thenReturn(entity);

        when(jsonSchemaMapper.toResponse(entity))
                .thenReturn(expectedResponse);

        GenerateSchemaResponse result =
                jsonSchemaFacade.getSchemaById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Employee", result.getName());
    }

    @Test
    void shouldDeleteSchemaSuccessfully() {

        jsonSchemaFacade.deleteSchema(1L);

        verify(jsonSchemaService).deleteById(1L);
    }

    @Test
    void shouldGetAllSchemasSuccessfully() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);
        entity.setName("Employee");

        GenerateSchemaResponse response =
                new GenerateSchemaResponse();
        response.setId(1L);
        response.setName("Employee");

        when(jsonSchemaService.getAllSchemas())
                .thenReturn(List.of(entity));

        when(jsonSchemaMapper.toResponseList(List.of(entity)))
                .thenReturn(List.of(response));

        List<GenerateSchemaResponse> result =
                jsonSchemaFacade.getAllSchemas();

        assertEquals(1, result.size());
        assertEquals("Employee", result.get(0).getName());
    }

    @Test
    void shouldGetAllSchemasWithPagination() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);
        entity.setName("Employee");

        GenerateSchemaResponse response =
                new GenerateSchemaResponse();
        response.setId(1L);
        response.setName("Employee");

        Page<JsonSchemaEntity> entityPage =
                new PageImpl<>(
                        List.of(entity),
                        PageRequest.of(0, 5),
                        1
                );

        Page<GenerateSchemaResponse> responsePage =
                new PageImpl<>(
                        List.of(response),
                        PageRequest.of(0, 5),
                        1
                );

        when(jsonSchemaService.getAllSchemas(any(PageRequest.class)))
                .thenReturn(entityPage);

        when(jsonSchemaMapper.toResponsePage(entityPage))
                .thenReturn(responsePage);

        Page<GenerateSchemaResponse> result =
                jsonSchemaFacade.getAllSchemas(PageRequest.of(0, 5));

        assertEquals(1, result.getTotalElements());
        assertEquals("Employee", result.getContent().get(0).getName());
    }

    @Test
    void shouldUpdateSchemaNameSuccessfully() {

        JsonSchemaEntity entity = new JsonSchemaEntity();
        entity.setId(1L);
        entity.setName("Updated Employee");

        GenerateSchemaResponse response =
                new GenerateSchemaResponse();
        response.setId(1L);
        response.setName("Updated Employee");

        when(jsonSchemaService.updateName(1L, "Updated Employee"))
                .thenReturn(entity);

        when(jsonSchemaMapper.toResponse(entity))
                .thenReturn(response);

        GenerateSchemaResponse result =
                jsonSchemaFacade.updateSchemaName(
                        1L, "Updated Employee"
                );

        assertEquals("Updated Employee", result.getName());
    }

    @Test
    void shouldValidateSchemaSuccessfully() {

        Object sampleJson = "{\"id\":101}";
        String json = "{\"id\":101}";

        when(objectMapper.writeValueAsString(sampleJson))
                .thenReturn(json);

        when(jsonSchemaService.validateSchema(1L, json))
                .thenReturn(List.of());

        ValidateSchemaResponse result =
                jsonSchemaFacade.validateSchema(1L, sampleJson);

        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void shouldReturnErrorsForInvalidJson() {

        Object sampleJson = "{\"id\":\"ABC\"}";
        String json = "{\"id\":\"ABC\"}";

        List<String> expectedErrors =
                List.of("/id: string found, integer expected");

        when(objectMapper.writeValueAsString(sampleJson))
                .thenReturn(json);

        when(jsonSchemaService.validateSchema(1L, json))
                .thenReturn(expectedErrors);

        ValidateSchemaResponse result =
                jsonSchemaFacade.validateSchema(1L, sampleJson);

        assertFalse(result.isValid());
        assertEquals(expectedErrors, result.getErrors());
    }

}

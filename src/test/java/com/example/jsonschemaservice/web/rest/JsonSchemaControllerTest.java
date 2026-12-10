
package com.example.jsonschemaservice.web.rest;

import com.example.jsonschemaservice.model.response.GenerateSchemaResponse;
import com.example.jsonschemaservice.service.facade.JsonSchemaFacade;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.example.jsonschemaservice.model.request.GenerateSchemaRequest;
import com.example.jsonschemaservice.model.request.UpdateSchemaRequest;
import com.example.jsonschemaservice.model.request.ValidateSchemaRequest;
import com.example.jsonschemaservice.model.response.ValidateSchemaResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;

import java.util.List;

@WebMvcTest(JsonSchemaController.class)
class JsonSchemaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JsonSchemaFacade jsonSchemaFacade;

    @Test
    void shouldGetSchemaByIdSuccessfully() throws Exception {

        GenerateSchemaResponse response =
                new GenerateSchemaResponse();

        response.setId(1L);
        response.setName("Employee");
        response.setSchema("{\"type\":\"object\"}");

        when(jsonSchemaFacade.getSchemaById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/schemas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Employee"));

        verify(jsonSchemaFacade).getSchemaById(1L);
    }

    @Test
    void shouldReturnNotFoundWhenSchemaDoesNotExist() throws Exception {

        when(jsonSchemaFacade.getSchemaById(99L))
                .thenThrow(new com.example.jsonschemaservice.model.exception.SchemaNotFoundException(
                        "Schema not found with id: 99"
                ));

        mockMvc.perform(get("/api/v1/schemas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Schema not found with id: 99"));
    }

    @Test
    void shouldGenerateSchemaSuccessfully() throws Exception {

        GenerateSchemaResponse response =
                new GenerateSchemaResponse();

        response.setId(1L);
        response.setName("Employee");
        response.setSchema("{\"type\":\"object\"}");

        when(jsonSchemaFacade.generateSchema(any(GenerateSchemaRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/schemas/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Employee",
                                "sampleJson": {
                                    "id": 101,
                                    "name": "Rahul"
                                }
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Employee"));
    }

    @Test
    void shouldGetAllSchemasSuccessfully() throws Exception {

        GenerateSchemaResponse response =
                new GenerateSchemaResponse();

        response.setId(1L);
        response.setName("Employee");

        Page<GenerateSchemaResponse> responsePage =
                new PageImpl<>(
                        List.of(response),
                        PageRequest.of(0, 5),
                        1
                );

        when(jsonSchemaFacade.getAllSchemas(any(PageRequest.class)))
                .thenReturn(responsePage);

        mockMvc.perform(get("/api/v1/schemas")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name")
                        .value("Employee"));
    }

    @Test
    void shouldUpdateSchemaSuccessfully() throws Exception {

        GenerateSchemaResponse response =
                new GenerateSchemaResponse();

        response.setId(1L);
        response.setName("Updated Employee");

        when(jsonSchemaFacade.updateSchemaName(
                eq(1L), eq("Updated Employee")))
                .thenReturn(response);

        mockMvc.perform(put("/api/v1/schemas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Updated Employee"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Updated Employee"));
    }

    @Test
    void shouldDeleteSchemaSuccessfully() throws Exception {

        doNothing().when(jsonSchemaFacade).deleteSchema(1L);

        mockMvc.perform(delete("/api/v1/schemas/1"))
                .andExpect(status().isNoContent());

        verify(jsonSchemaFacade).deleteSchema(1L);
    }

    @Test
    void shouldValidateSchemaSuccessfully() throws Exception {

        ValidateSchemaResponse response =
                new ValidateSchemaResponse();

        response.setValid(true);
        response.setErrors(List.of());

        when(jsonSchemaFacade.validateSchema(eq(1L), any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/schemas/1/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "sampleJson": {
                                    "id": 101,
                                    "name": "Rahul"
                                }
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

}

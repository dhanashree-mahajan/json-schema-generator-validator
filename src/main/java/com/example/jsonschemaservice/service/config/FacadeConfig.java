
package com.example.jsonschemaservice.service.config;

import com.example.jsonschemaservice.service.facade.JsonSchemaFacade;
import com.example.jsonschemaservice.service.generator.JsonSchemaGenerator;
import com.example.jsonschemaservice.service.mapper.JsonSchemaMapper;
import com.example.jsonschemaservice.service.api.JsonSchemaService;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FacadeConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return JsonMapper.builder().build();
    }

    @Bean
    public JsonSchemaFacade jsonSchemaFacade(
            JsonSchemaGenerator jsonSchemaGenerator,
            JsonSchemaMapper jsonSchemaMapper,
            JsonSchemaService jsonSchemaService,
            ObjectMapper objectMapper) {

        return new JsonSchemaFacade(
                jsonSchemaGenerator,
                jsonSchemaMapper,
                jsonSchemaService,
                objectMapper
        );
    }
}

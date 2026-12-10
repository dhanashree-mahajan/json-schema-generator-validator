
package com.example.jsonschemaservice.web.rest;

import com.example.jsonschemaservice.model.request.GenerateSchemaRequest;
import com.example.jsonschemaservice.model.response.GenerateSchemaResponse;
import com.example.jsonschemaservice.service.facade.JsonSchemaFacade;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.example.jsonschemaservice.model.request.UpdateSchemaRequest;
import com.example.jsonschemaservice.model.request.ValidateSchemaRequest;
import com.example.jsonschemaservice.model.response.ValidateSchemaResponse;

@RestController
@RequestMapping("/api/v1/schemas")
@RequiredArgsConstructor
public class JsonSchemaController {

    private final JsonSchemaFacade jsonSchemaFacade;

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public GenerateSchemaResponse generateSchema(
            @Valid @RequestBody GenerateSchemaRequest request) {

        return jsonSchemaFacade.generateSchema(request);
    }

    @GetMapping("/{id}")
    public GenerateSchemaResponse getSchemaById(
            @PathVariable Long id) {

        return jsonSchemaFacade.getSchemaById(id);
    }

    @GetMapping
    public Page<GenerateSchemaResponse> getAllSchemas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id,asc") String sort) {

        String[] sortParams = sort.split(",");

        String sortField = sortParams[0];

        Sort.Direction direction = sortParams.length > 1
                ? Sort.Direction.fromString(sortParams[1])
                : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortField)
        );

        return jsonSchemaFacade.getAllSchemas(pageable);
    }
    @PutMapping("/{id}")
    public GenerateSchemaResponse updateSchema(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSchemaRequest request) {

        return jsonSchemaFacade.updateSchemaName(
                id,
                request.getName()
        );
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSchema(@PathVariable Long id) {

        jsonSchemaFacade.deleteSchema(id);
    }
    @PostMapping("/{id}/validate")
    public ValidateSchemaResponse validateSchema(
            @PathVariable Long id,
            @Valid @RequestBody ValidateSchemaRequest request) {

        return jsonSchemaFacade.validateSchema(
                id,
                request.getSampleJson()
        );
    }
}

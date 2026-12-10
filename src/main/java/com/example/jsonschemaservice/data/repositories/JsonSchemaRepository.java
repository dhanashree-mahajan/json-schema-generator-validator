
package com.example.jsonschemaservice.data.repositories;

import com.example.jsonschemaservice.data.entities.JsonSchemaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JsonSchemaRepository
        extends JpaRepository<JsonSchemaEntity, Long> {

}

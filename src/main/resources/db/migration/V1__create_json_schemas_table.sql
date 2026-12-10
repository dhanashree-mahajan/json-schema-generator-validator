CREATE TABLE json_schemas (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              name VARCHAR(255) NOT NULL,
                              schema_json TEXT NOT NULL,
                              created_at DATETIME NOT NULL
);
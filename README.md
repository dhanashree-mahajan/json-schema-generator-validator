# JSON Schema Generator & Validator Service

A Spring Boot REST API application that automatically generates JSON Schemas from sample JSON data, stores schemas in MySQL, and validates JSON data against saved schemas.

## Features

- Generate JSON Schema automatically from sample JSON.
- Save generated schemas in MySQL.
- Retrieve schemas by ID.
- Retrieve all schemas with pagination.
- Update schema names.
- Delete saved schemas.
- Validate JSON data against an existing schema.
- Return detailed validation errors for invalid JSON.
- Support JSON Schema Draft 2020-12.
- API documentation using Swagger UI.
- Docker-based application deployment.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.1.2 | Backend framework |
| Spring Web MVC | REST APIs |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL 5.7 | Database |
| Flyway | Database migrations |
| Maven | Build management |
| NetworkNT JSON Schema Validator | JSON validation |
| Docker | Containerization |
| Swagger / OpenAPI | API documentation |
| JUnit 5 | Unit and integration testing |
| Mockito | Mock testing |

## Project Architecture

The application follows a layered architecture:

```text
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
MySQL Database
```

Main responsibilities:

- **Controller:** Handles incoming HTTP requests.
- **Service:** Implements business logic.
- **Repository:** Performs database operations.
- **Entity:** Represents database tables.
- **DTO:** Transfers request and response data.
- **Generator:** Generates JSON Schema from sample JSON.
- **Validator:** Validates JSON against generated schemas.

## REST API Endpoints

Base URL:

`http://localhost:8080/api/v1/schemas`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/generate` | Generate and save a JSON Schema |
| GET | `/{id}` | Retrieve schema by ID |
| GET | `/` | Retrieve schemas with pagination |
| PUT | `/{id}` | Update schema name |
| DELETE | `/{id}` | Delete a schema |
| POST | `/{id}/validate` | Validate JSON against a saved schema |

## Sample API Requests

### 1. Generate Schema

**POST** `/api/v1/schemas/generate`

Request:

```json
{
  "name": "Student Schema",
  "sampleJson": {
    "id": 1,
    "name": "Rahul",
    "age": 22
  }
}
```

### 2. Validate JSON

**POST** `/api/v1/schemas/2/validate`

Request:

```json
{
  "sampleJson": {
    "id": 2,
    "name": "Amit",
    "age": 23
  }
}
```

Successful response:

```json
{
  "errors": [],
  "valid": true
}
```

Invalid JSON response:

```json
{
  "errors": [
    "/id: string found, integer expected"
  ],
  "valid": false
}
```

## Database

Database: `json_schema_service`

The application uses MySQL to store generated schemas.

Flyway manages database schema migrations automatically when the application starts.

## Docker Setup

The application is packaged and executed inside a Docker container.

### Prerequisites

- Java 21
- Docker Desktop
- MySQL container
- Maven (or Docker-based Maven build)

### Build Docker Image

From the project root directory:

```bash
docker compose build app
```

### Start Infrastructure Containers

If the existing infrastructure containers are stopped:

```bash
docker start mysql-local redis-local rabbitmq-local elasticsearch-local
```

### Start Application

```bash
docker compose up -d --no-deps app
```

### Check Running Containers

```bash
docker ps
```

### View Application Logs

```bash
docker logs -f json-schema-service
```

### Access Application

Swagger UI:

http://localhost:8080/swagger-ui/index.html

Application health:

http://localhost:8080/actuator/health

## Testing

The application has been tested using unit tests, integration tests, and Swagger UI.

**Test results:**

- 43 unit tests passed.
- 6 integration tests passed.
- 49 total automated tests passed.

Manual API testing confirmed:

- Schema generation.
- Schema retrieval.
- Pagination.
- Schema updates.
- Schema deletion.
- Handling of deleted schema IDs.
- Successful JSON validation.
- Invalid JSON validation with error messages.


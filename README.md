# Asterix API

[English](README.md) · [Deutsch](README.de.md) · [العربية](README.ar.md)

A small REST API for managing Asterix characters, built with Java and Spring Boot.
This is a **learning project** from a Java bootcamp (2024) — it demonstrates a clean
Controller / Service / Repository structure, MongoDB persistence and unit tests.
It is not a production service, and there is no live demo; it runs locally.

This project is API-only (no web UI), so the language switch lives in these README files.

## Tech stack

- Java 21
- Spring Boot 3.3.4 (Spring Web, Spring Data MongoDB)
- MongoDB
- Maven (wrapper included)
- JUnit 5 + Mockito for tests

## Architecture

| Class | Responsibility |
| --- | --- |
| `CharacterController` | REST endpoints under `/asterix/characters` |
| `AsterixController` | Small API index at `GET /asterix` |
| `CharacterService` | Business logic: validation, not-found handling |
| `CharacterRepository` | Spring Data `MongoRepository` |
| `IdService` | Generates UUIDs for new characters |
| `Character` | Java `record`, stored as a MongoDB document |

## Endpoints

| Method | Path | Description | Success | Errors |
| --- | --- | --- | --- | --- |
| GET | `/asterix` | API index | 200 | – |
| GET | `/asterix/characters` | List all characters | 200 | – |
| GET | `/asterix/characters/{id}` | Get one character | 200 | 404 |
| POST | `/asterix/characters` | Create a character (ID is generated) | 201 + `Location` | 400 |
| PUT | `/asterix/characters/{id}` | Update a character (body ID must match path ID) | 200 | 400, 404 |
| DELETE | `/asterix/characters/{id}` | Delete a character | 204 | 404 |

A character looks like this:

```json
{
  "id": "generated-uuid",
  "name": "Asterix",
  "age": 35,
  "profession": "Krieger"
}
```

Validation: `name` and `profession` must not be blank, `age` must be between 0 and 150.
Invalid input returns `400` with an error message, e.g. `{"error": "Name must not be blank"}`.
Updating or deleting a character that does not exist returns `404`.

### Examples

```bash
# Create a character
curl -i -X POST http://localhost:8080/asterix/characters \
  -H "Content-Type: application/json" \
  -d '{"name":"Asterix","age":35,"profession":"Krieger"}'

# List all characters
curl http://localhost:8080/asterix/characters

# Get / update / delete one character (replace <id> with a real ID)
curl http://localhost:8080/asterix/characters/<id>

curl -X PUT http://localhost:8080/asterix/characters/<id> \
  -H "Content-Type: application/json" \
  -d '{"id":"<id>","name":"Asterix","age":36,"profession":"Krieger"}'

curl -X DELETE http://localhost:8080/asterix/characters/<id>
```

## Run locally

Requirements: JDK 21 and a MongoDB instance.

The database connection is read from the `MONGODB_URI` environment variable.
If it is not set, the API falls back to `mongodb://localhost:27017/asterix_api`,
so a locally running MongoDB works out of the box.

```bash
# optional: point to your own MongoDB
export MONGODB_URI="mongodb://localhost:27017/asterix_api"

./mvnw spring-boot:run
```

The API then listens on `http://localhost:8080`.

## Tests

```bash
./mvnw test
```

`CharacterServiceTest` covers the service logic (create, list, find, update, delete,
validation and not-found cases) with Mockito mocks.
`CharacterControllerTest` checks the HTTP behaviour (201 + `Location`, 400, 404)
with standalone MockMvc, without needing a database.

## Known limitations

- Learning project: no authentication, no pagination, no OpenAPI/Swagger documentation yet.
- No live demo — run it locally as described above.

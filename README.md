# Werewolf Game Backend

A simple REST API for managing **factions** and their **game roles**, built with Spring Boot and PostgreSQL.
One faction can have many game roles; each game role belongs to exactly one faction (one-to-many relationship).

## Tech stack

- Java 21
- Spring Boot 4.1.1 (Web MVC, Data JPA, Validation)
- PostgreSQL
- Maven (wrapper included)
- JUnit 5 + Mockito for unit tests

## Project structure

```
src/main/java/com/ltp/werewolf
├── WerewolfApplication.java
├── config/          # CorsConfig
├── controller/      # FactionController, GameRoleController
├── service/         # FactionService, GameRoleService (business logic)
├── repository/      # FactionRepository, GameRoleRepository
├── entity/          # Faction, GameRole (JPA entities)
├── dto/             # request/response objects
└── exception/       # custom exceptions + GlobalExceptionHandler (maps them to HTTP responses)
src/test/java/com/ltp/werewolf/service   # unit tests
frontend/index.html                      # simple web page that calls the API
```

Entities are never returned directly — every endpoint returns a DTO.

## Data model

| Table    | Columns                                         |
|----------|-------------------------------------------------|
| `faction` | `id`, `name`                                    |
| `game_role` | `id`, `name`, `faction_id` → references `faction(id)` |

`GameRole` is the owning side of the relationship (`@ManyToOne` + `@JoinColumn(name = "faction_id")`);
`Faction` maps the reverse side with `@OneToMany(mappedBy = "faction")`.

## Getting started

### Prerequisites

- JDK 21
- PostgreSQL running on `localhost:5432`

### 1. Create the database

On Windows, run `Cai-database.bat`. It creates the `werewolf` database and the tables in `schema.sql` if they are missing.
Hibernate only checks the tables (`spring.jpa.hibernate.ddl-auto=validate`); it does not create them.

### 2. Set the database password

The password is not stored in the code. Either put `DB_PASSWORD=your_password` in a `local.properties` file in the project root (do not commit it), or set an environment variable.

Windows (PowerShell):
```powershell
$env:DB_PASSWORD="your_password"
```

macOS / Linux:
```bash
export DB_PASSWORD=your_password
```

If you run the app from IntelliJ, add `DB_PASSWORD` under **Run Configuration → Environment variables** instead.

The default database user is `postgres`. Change it in `src/main/resources/application.properties` if needed.

### 3. Run the application

```bash
./mvnw spring-boot:run
```

The API starts at `http://localhost:8080`.

## API endpoints

### Factions — `/api/factions`

| Method | Path                | Description         | Success | Errors   |
|--------|---------------------|---------------------|---------|----------|
| GET    | `/api/factions`      | List all factions    | 200     | —        |
| GET    | `/api/factions/{id}` | Get one faction      | 200     | 404      |
| POST   | `/api/factions`      | Create a faction    | 201     | 400      |
| PUT    | `/api/factions/{id}` | Update a faction    | 200     | 400, 404 |
| DELETE | `/api/factions/{id}` | Delete a faction    | 204     | 404, 409 |

A faction that still has game roles **cannot be deleted** — the API returns `409 Conflict`. Delete the faction's game roles first.

### Game roles — `/api/game-roles`

| Method | Path              | Description       | Success | Errors   |
|--------|-------------------|-------------------|---------|----------|
| GET    | `/api/game-roles`      | List all game roles    | 200     | —        |
| GET    | `/api/game-roles/{id}` | Get one game role      | 200     | 404      |
| POST   | `/api/game-roles`      | Create a game role     | 201     | 400, 404 |
| PUT    | `/api/game-roles/{id}` | Update a game role     | 200     | 400, 404 |
| DELETE | `/api/game-roles/{id}` | Delete a game role     | 204     | 404      |

Creating or updating a game role returns `404` if the given `factionId` does not exist.

`POST` requests return a `Location` header pointing to the new resource, e.g. `Location: /api/game-roles/3`.

## Request and response examples

### Create a faction

```http
POST /api/factions
Content-Type: application/json

{
  "name": "Villagers"
}
```

Response `201 Created`:
```json
{
  "id": 1,
  "name": "Villagers"
}
```

### Create a game role

```http
POST /api/game-roles
Content-Type: application/json

{
  "name": "Seer",
  "factionId": 1
}
```

Response `201 Created`:
```json
{
  "id": 1,
  "name": "Seer",
  "faction": {
    "id": 1,
    "name": "Villagers"
  }
}
```

### Validation rules

| Request               | Field      | Rule                          |
|-----------------------|------------|-------------------------------|
| Create/Update faction  | `name`     | required, not blank, max 255 characters |
| Create/Update game role    | `name`     | required, not blank, max 255 characters |
| Create/Update game role    | `factionId` | required                      |

## Error format

All errors share the same response body:

```json
{
  "message": "...",
  "errors": { ... }
}
```

Validation error — `400 Bad Request`:
```json
{
  "message": "Validation failed",
  "errors": {
    "name": "must not be blank"
  }
}
```

Not found — `404 Not Found`:
```json
{
  "message": "Game role not found with id: 99",
  "errors": null
}
```

Faction still has roles — `409 Conflict`:
```json
{
  "message": "Faction with the id 1 still has roles",
  "errors": null
}
```

Other errors use the same body:

| Status | `message` | When |
|--------|-----------|------|
| 400 | `Invalid parameter` | a path value has the wrong type, e.g. `/api/factions/abc` |
| 400 | `Malformed JSON request` | the body is not valid JSON |
| 409 | `The operation violates a database constraint` | the database rejects the change |
| 404, 405, 415, ... | `Request failed` | unknown URL, unsupported method or content type |
| 500 | `Unexpected server error` | anything else; details go to the server log only |

## Running the tests

```bash
./mvnw test
```

19 unit tests cover every branch of the service layer:

- `FactionServiceTest` — 9 tests
- `GameRoleServiceTest` — 10 tests

Repositories are mocked with Mockito, so the tests do not need a running database.

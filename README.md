# Pokemon Hub — Ballast Lane Technical Interview Exercise

Spring Boot + React solution for the Ballast Lane Java technical assessment.
Implements Clean Architecture, TDD-oriented unit tests, PokeAPI integration,
local relational persistence, JWT authentication, caching, and a responsive frontend.

## Stack


| Layer    | Technology                                                                            |
| -------- | ------------------------------------------------------------------------------------- |
| Backend  | Java 21, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA, WebClient, Caffeine |
| Database | H2 (file-backed, demo-ready)                                                          |
| Frontend | React 18, TypeScript, Vite, React Router                                              |
| Delivery | Docker / docker-compose                                                               |


## User stories covered

1. **Pokemon Enumeration** — `GET /api/pokemon?page=&size=` returns paginated results with sprite, categories, mass, and skills. Responses are cached.
2. **Detailed View** — `GET /api/pokemon/{nameOrId}` returns image, base stats, English description, and evolution line.
3. **Data Synchronization** — authenticated `POST /api/local/pokemon/sync/{nameOrId}` replicates PokeAPI data into the local store and seeds proprietary fields (`localizedName`, `region`, `internalTag`).
4. **Local Data Modification** — authenticated CRUD for local Pokemon with `400` validation errors and `404` for missing records.

## Architecture

```
adapter/web          → HTTP controllers + exception handling
application          → use-case services + DTOs / validation
domain               → models, ports, domain exceptions
infrastructure       → JPA adapters, PokeAPI client, JWT/security, cache, seeding
```

Domain and application layers do not depend on Spring Web or JPA entities.
Persistence and external APIs are reached through ports.

## Quick start (local)

### Prerequisites

- JDK 21+
- Maven 3.9+
- Node.js 20+

### Backend

```bash
cd backend
mvn spring-boot:run
```

API: `http://localhost:8080`

### Frontend

```bash
cd frontend
npm install
npm run dev
```

UI: `http://localhost:5173` (proxies `/api` to the backend)

### Demo credentials


| Field    | Value     |
| -------- | --------- |
| Username | `demo`    |
| Password | `demo123` |


Seeded local Pokemon: Bulbasaur, Pikachu.

## Docker

```bash
docker compose up --build
```

- UI + reverse-proxied API: `http://localhost`
- Direct API: `http://localhost:8080`

Backend-only image:

```bash
docker build -t pokemon-api ./backend
docker run --rm -p 8080:8080 pokemon-api
```

## API map

### Public

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/pokemon`
- `GET /api/pokemon/{nameOrId}`

### Protected (Bearer JWT)

- `GET /api/local/pokemon`
- `GET /api/local/pokemon/{id}`
- `POST /api/local/pokemon/sync/{nameOrId}`
- `POST /api/local/pokemon` body: `{ "nameOrId": "pikachu" }`
- `PUT /api/local/pokemon/{id}`
- `DELETE /api/local/pokemon/{id}`

### Example update payload

```json
{
  "localizedName": "Pikachu LATAM",
  "region": "Johto",
  "internalTag": "priority"
}
```

## Tests

```bash
cd backend
mvn test
```

Unit tests cover catalog paging, auth registration/login validation, and local sync/update/delete behavior.

## GenAI exercise

See `[GENAI.md](./GENAI.md)` for the required prompt-engineering write-up for a task management API scaffold.

## Author

Prepared for the Ballast Lane Java technical interview exercise (Samuel Ocampo).
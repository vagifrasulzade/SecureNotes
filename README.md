# SecureNotes

A secure, encrypted note-taking REST API built with Spring Boot. Notes are stored
**encrypted at rest** (AES-256-GCM), protected behind **JWT authentication**, and can be
shared with other users, versioned, and exposed through revocable public links — every
sensitive action is written to an audit log.

## Features

- 🔐 **Encryption at rest** — note titles and contents are encrypted with AES-256-GCM before
  they ever touch the database. The plaintext is only decrypted on read for authorized callers.
- 👤 **JWT authentication** — register / login return a signed (HS256) access token.
- 🤝 **Sharing** — grant another user `READ`, `WRITE`, or `DELETE` permission on a note, with an
  optional expiry. Expired shares are swept automatically every 5 minutes.
- 🕓 **Version history** — every create/update snapshots the note; previous versions can be
  listed, viewed, and restored.
- 🔗 **Public links** — generate a tokenized, optionally-expiring public link to a note. Only a
  SHA-256 hash of the token is stored; the raw token is shown once at creation.
- 📝 **Audit log** — create, update, delete, share, and public-link events are recorded.
- 📖 **OpenAPI / Swagger UI** — interactive API docs out of the box.

## Tech stack

| Layer | Technology |
|-------|------------|
| Language | Java 25 |
| Framework | Spring Boot 4.1 (Web, Security, Data JPA, Validation) |
| Database | PostgreSQL |
| Migrations | Flyway |
| ORM | Hibernate 7 |
| Auth | JJWT (HS256) |
| Crypto | AES-256-GCM (JDK `javax.crypto`) |
| Docs | springdoc-openapi (Swagger UI) |
| Build | Maven (wrapper included) |

## Project layout

```
com.securenotes
├── config        # AppProperties, security & OpenAPI config
├── controller    # REST endpoints
├── crypto        # AesGcmEncryptor (AES-256-GCM)
├── dto           # request/response records
├── entity        # JPA entities
├── enums         # SharePermission, AuditEventType
├── exception     # domain exceptions + global handler
├── mapper        # entity → DTO mappers
├── repository    # Spring Data JPA repositories
├── security      # JWT service, filter, AuthUtil
└── service       # business logic (Auth, Note, Share, Version, PublicLink, Audit)
```

## Prerequisites

- JDK 25
- PostgreSQL (running locally or reachable)
- `openssl` (only for generating keys, optional)

## Getting started

### 1. Create the database

```sql
CREATE DATABASE securenotes;
```

### 2. Configure secrets

Copy the example env file and fill in real values:

```bash
cp .env.example .env
```

Generate strong secrets:

```bash
# JWT signing secret (min 32 bytes)
openssl rand -base64 48

# AES-256 master key — must decode to exactly 32 bytes
openssl rand -base64 32
```

Put them in `.env`:

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/securenotes
DB_USERNAME=postgres
DB_PASSWORD=your-db-password

SECURENOTES_JWT_SECRET=<openssl rand -base64 48>
SECURENOTES_JWT_TTL_SECONDS=3600

SECURENOTES_ENCRYPTION_KEY=<openssl rand -base64 32>
SECURENOTES_KEY_VERSION=1

SECURENOTES_PUBLIC_LINK_BASE_URL=http://localhost:8080
```

> `.env` is git-ignored and loaded automatically by Spring via
> `spring.config.import: optional:file:.env[.properties]` — no extra dependency required.

### 3. Run

```bash
./mvnw spring-boot:run
```

Flyway applies the schema migrations on first start. The app listens on
`http://localhost:8080` (override with `SERVER_PORT`).

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

## Configuration

Bound from `application.yaml` (prefix `app`) via `AppProperties`. Every value has an
environment-variable override:

| Env var | Default | Description |
|---------|---------|-------------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/securenotes` | JDBC URL |
| `DB_USERNAME` | `postgres` | DB user |
| `DB_PASSWORD` | *(empty)* | DB password |
| `SERVER_PORT` | `8080` | HTTP port |
| `SECURENOTES_JWT_SECRET` | *(required)* | HS256 signing secret, ≥ 32 bytes |
| `SECURENOTES_JWT_TTL_SECONDS` | `3600` | Access-token lifetime |
| `SECURENOTES_ENCRYPTION_KEY` | *(required)* | base64-encoded 32-byte AES key |
| `SECURENOTES_KEY_VERSION` | `1` | Key version byte (1–127) tagged into ciphertext |
| `SECURENOTES_PUBLIC_LINK_BASE_URL` | `http://localhost:8080` | Base URL used to build public link URLs |

## Authentication flow

1. `POST /api/auth/register` or `POST /api/auth/login` → returns an `AuthResponse` containing a
   `Bearer` access token.
2. Send the token on every protected request:

   ```
   Authorization: Bearer <accessToken>
   ```

In Swagger UI, click **Authorize** and paste the token.

## API endpoints

### Auth — `/api/auth` (public)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/register` | Create account, returns access token |
| POST | `/login` | Authenticate, returns access token |

### Notes — `/api/notes` (bearer)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/` | Create a note |
| GET | `/` | List own notes (paged) |
| GET | `/shared-with-me` | List notes shared with me (paged) |
| GET | `/{id}` | Get a decrypted note (owner or shared) |
| PUT | `/{id}` | Update a note (needs edit permission) |
| DELETE | `/{id}` | Delete a note (owner only) |

Paged endpoints accept `page`, `size`, and `sort` query parameters, e.g.
`GET /api/notes?page=0&size=20&sort=updatedAt,desc`.

### Sharing — `/api/notes/{noteId}/shares` (bearer, owner only)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/` | Grant/update a share |
| GET | `/` | List a note's shares |
| DELETE | `/{recipientId}` | Revoke a share |

### Version history — `/api/notes/{noteId}/versions` (bearer)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/` | List versions (newest first) |
| GET | `/{versionNumber}` | Get a specific version |
| POST | `/{versionNumber}/restore` | Restore a version (needs edit permission) |

### Public links — (bearer, except resolve)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/notes/{noteId}/public-links` | Create a public link (returns the raw token once) |
| GET | `/api/notes/{noteId}/public-links` | List a note's public links |
| DELETE | `/api/notes/{noteId}/public-links/{linkId}` | Revoke a public link |
| GET | `/api/public/notes/{token}` | **Public** — view a note by token (no auth) |

## Access model

Access is resolved per note as one of `NONE → READ → EDIT → OWNER`:

- **Owner** — full control (read, edit, delete, share, public links).
- **Shared recipient** — `READ` (view) or `EDIT` (view + update/restore); `DELETE` share
  permission maps to edit-level access. Expired shares grant nothing.
- Requesting a note you have no access to returns **404** (existence is not leaked); having
  access but insufficient permission returns **403**.

## Encryption notes

- Ciphertext format (base64): `[1-byte key version][12-byte IV][ciphertext + 128-bit GCM tag]`.
- The master key must decode to exactly **32 bytes** (AES-256). The app fails fast on startup
  if it doesn't.
- `SECURENOTES_KEY_VERSION` is stamped into each ciphertext, leaving room for future key
  rotation.

## Database & migrations

Schema is managed by Flyway (`src/main/resources/db/migration`):

- `V1__init_schema.sql` — tables, indexes.
- `V2__cascade_note_deletes.sql` — `ON DELETE CASCADE` for a note's versions, shares, and
  public links.

`spring.jpa.hibernate.ddl-auto=validate` — Hibernate validates the schema against the entities
but never modifies it; all schema changes go through Flyway.

## Build

```bash
./mvnw clean package     # build a runnable jar
./mvnw test              # run tests
```

# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

Spring Boot 3.5 / Java 21 backend for a "Biblioteca" (library) API, built with an **API-first** workflow: the OpenAPI contract in `src/main/resources/openapi/openapi.yaml` is the source of truth, and Java interfaces/models are generated from it at build time via the `openapi-generator-maven-plugin`. The project is currently at an early/skeleton stage — the contract and generation pipeline are in place, but controller implementations, MongoDB entities/repositories, and the Open Library circuit-breaker integration described in the spec have not been written yet.

## Commands

- Build (also runs code generation): `./mvnw compile` or `./mvnw.cmd compile` (Windows)
- Run the app: `./mvnw spring-boot:run`
- Run all tests: `./mvnw test`
- Run a single test class: `./mvnw test -Dtest=ApiFirstApplicationTests`
- Package: `./mvnw package`
- Regenerate OpenAPI sources only: `./mvnw generate-sources` (output goes to `target/generated-sources/openapi`)

The app requires a MongoDB connection (via `spring-boot-starter-data-mongodb`); `application.properties` currently only sets `spring.application.name` and does not configure a `spring.data.mongodb.uri`, so a local Mongo instance/connection string needs to be added before running against real data.

## Architecture: API-first code generation

The core workflow to understand before touching anything in this repo:

1. **`src/main/resources/openapi/openapi.yaml`** is hand-edited and defines the entire contract: paths, request/response schemas, and examples. It groups endpoints under two tags — `Libros` (CRUD for books in MongoDB) and `Autores` (read-only enrichment from the external Open Library API, guarded by a circuit breaker).
2. The Maven build (`pom.xml`, `openapi-generator-maven-plugin`) reads that YAML and generates, per tag:
   - An **interface-only** API contract (`interfaceOnly=true`) under `com.jairo.course.apifirst.generated.api` — e.g. `LibrosApi`, `AutoresApi`. Controllers are meant to `implements` these interfaces, not extend a generated abstract class.
   - DTOs under `com.jairo.course.apifirst.generated.model` — e.g. `LibroDto`, `LibroRequest`, `AutorExternoDto`, `ErrorDto`. These are annotated with Lombok `@Data @Builder @NoArgsConstructor @AllArgsConstructor` via `additionalModelTypeAnnotations` in the plugin config.
3. Generated code lives only under `target/generated-sources/openapi` — never edit it directly; edit the YAML and rebuild instead. Since it's git-ignored, a fresh checkout requires at least `./mvnw generate-sources` (or `compile`) before the project will resolve in an IDE.
4. When adding/changing an endpoint or schema, the workflow is always: edit `openapi.yaml` → rebuild → implement/update the corresponding `*Api` interface in a `@RestController` (not yet created for any tag) → wire it to a MongoDB repository (for `Libros`) or an external `RestClient`/`WebClient` call with Resilience4j circuit breaker (for `Autores`).

## Domain notes from the contract

- `Libros`: standard CRUD (`POST/GET /api/libros`, `GET/PUT/DELETE /api/libros/{id}`) backed by MongoDB; `id` is a MongoDB ObjectId string.
- `Autores`: `GET /api/autores/libro/{libroId}` looks up a book locally, then calls Open Library using its `autorOpenLibraryId`. The response's `fuenteDatos` field (`open-library` | `fallback` | `local`) and the `X-Data-Source` / `X-Circuit-Breaker-State` response headers communicate whether real, fallback, or local data was returned — this is the contract for surfacing circuit breaker state to clients, so any implementation must populate these rather than silently falling back.
- `spring-cloud-starter-circuitbreaker-resilience4j` is already a dependency (a plain `resilience4j-spring-boot3` dependency is present but commented out in `pom.xml` — don't re-enable both at once).
- Errors are returned as `ErrorDto` (`status`, `mensaje`, `timestamp`) for 400/404/409 cases per the spec.

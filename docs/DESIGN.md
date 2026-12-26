# Technical & Scalability Design

## 1. Architecture Overview
The application follows a layered Spring Boot architecture to separate HTTP handling, business logic, mapping, and persistence:

```mermaid
flowchart LR
    C[Client / Swagger UI] --> CTRL[Controller Layer]
    CTRL --> SVC[Service Layer]
    SVC --> MAP[Mapper]
    SVC --> REPO[Spring Data JPA Repository]
    REPO --> DB[(PostgreSQL: Baggage_db)]
    CTRL -. Validation / Errors .-> ADV[GlobalExceptionHandler]
```

- **Controller:** Thin REST endpoints returning proper HTTP status codes (`200`, `201`, `204`, `400`, `404`, `409`).
- **DTOs (Java Records):** Decouple API payloads from database entities and enforce Bean Validation (`@NotBlank`, `@Email`, `@NotNull`).
- **Service Layer:** Interfaces + implementations handling business rules (duplicate email check, unique `claimId` generation, default check-in location, status grouping via Java Streams).
- **Repository Layer:** Spring Data JPA interfaces with `JpaSpecificationExecutor` for composable multi-criteria filtering.
- **Error Handling:** `@RestControllerAdvice` maps exceptions into a consistent JSON `ErrorResponse` without leaking stack traces.

## 2. Data Model

- **`users` table:** `user_id` (PK), `first_name`, `last_name`, `email` (`UNIQUE NOT NULL`).
- **`baggage` table:** `claim_id` (PK), `location`, `status` (enum string), `user_id` (`FK REFERENCES users(user_id) NOT NULL`).
- **Relationship:** One-to-Many (`1 User : N Baggage`) with the foreign key on the `baggage` table and `FetchType.LAZY` to prevent unnecessary joins and N+1 queries.

## 3. Key Design Decisions & Trade-Offs

| Decision | Choice Made | Why |
| :--- | :--- | :--- |
| Entities vs. DTOs | Mutable JPA classes for `@Entity`; Java `record`s for DTOs | Hibernate requires non-final classes with no-arg constructors; records keep API contracts immutable and concise. |
| Filtering approach | JPA `Specification` (`BaggageSpecification`) | Scales cleanly across optional filter combinations (`status`, `location`, `userId`) without creating dozens of repository methods. |
| Relationship fetch type | `FetchType.LAZY` | Avoids eagerly loading every baggage row whenever a user is fetched. |
| Status field | `@Enumerated(EnumType.STRING)` | Prevents invalid statuses and stays readable in SQL queries (unlike ordinal integers). |
| Deletion model | Hard delete on `claimBaggage` | Matches the core requirement cleanly; for production compliance, a soft-delete column (`claimed_at`/`deleted_at`) would be preferred. |

## 4. Scalability Evolution Plan
If traffic and record counts grow significantly (millions of records, thousands of concurrent users), the system would evolve in stages:

1. **Database & Query Scale**
    - Replace `ddl-auto=update` with versioned **Flyway** migrations.
    - Add B-tree indexes on `baggage(status)`, `baggage(user_id)`, and `baggage(location)` plus trigram (`pg_trgm`) or full-text indexes for partial location searches.
    - Switch deep offset pagination to **cursor/keyset pagination** to keep page queries fast.
    - Add PostgreSQL **read replicas** (routing `GET` queries to replicas) and partition large historical baggage tables by date.
    - Move `getStatusSummary()` from in-memory `findAll()` + Streams to a SQL `GROUP BY` query or materialized view.

2. **Search & Caching**
    - Introduce **OpenSearch / Elasticsearch** (synced via CDC/Debezium or transactional outbox) for fuzzy, multi-field search at scale.
    - Add **Redis** caching for read-heavy endpoints such as status summaries and hot lookups.

3. **Concurrency, Reliability & Security**
    - Add optimistic locking (`@Version` column) on `Baggage` to prevent lost updates when multiple handlers modify the same record simultaneously.
    - Add **Spring Security** with OAuth2/JWT authentication and role-based access control (`USER` vs. `ADMIN` endpoints).
    - Rate-limit public endpoints and introduce **soft deletes** + an audit history table (`baggage_status_history`).

4. **Application Scale & Observability(Future State — Not Currently Implemented)**
    - Run stateless horizontally scaled instances behind a load balancer.
    - Offload slow workflows (notifications, reporting, analytics) to an async queue (Kafka / SQS).
    - Add structured logging with correlation IDs, Micrometer metrics (Prometheus/Grafana), and distributed tracing (OpenTelemetry).
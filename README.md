# User & Baggage Tracking System

A Spring Boot REST API for managing users and tracking their checked-in baggage (1:N relationship) with PostgreSQL persistence, multi-criteria filtering, pagination, validation, centralized error handling, Swagger UI documentation, and automated unit tests.

Problem requirement asked in mail : https://drive.google.com/file/d/1GGJ_BK6wjyqWp5mKOa61-I1ZDW64aWaG/view?usp=drive_link     
Problem Statement to demonstrate the requirement : https://drive.google.com/file/d/1JGNuObngnVll6rW5-O_4NehbOZzkIoE9/view?usp=drive_link

## Tech Stack
- **Java** 21+ (compiled on JDK 23)
- **Spring Boot** 4.2.1 (`spring-boot-starter-webmvc`, `data-jpa`, `validation`)
- **Database:** PostgreSQL (`Baggage_db`)
- **API Docs:** Springdoc OpenAPI / Swagger UI (`3.2.1` / `3.3.1`)
- **Boilerplate Reduction:** Lombok
- **Testing:** JUnit 5 & Mockito (`spring-boot-starter-test`)

## Prerequisites
- JDK 21 or higher
- PostgreSQL Server running locally (default port `5432`)
- Maven (or the included Maven Wrapper)

## Setup & Run

1. **Create the PostgreSQL database** (via pgAdmin or `psql`):
   ```sql
   CREATE DATABASE "Baggage_db";
   ```

2. **Configure `src/main/resources/application.properties`:**
   ```properties
   server.port=8081
   spring.datasource.url=jdbc:postgresql://localhost:5432/Baggage_db
   spring.datasource.username=postgres
   spring.datasource.password=YOUR_POSTGRES_PASSWORD
   spring.datasource.driver-class-name=org.postgresql.Driver

   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true
   ```

3. **Start the application:**
    - In IntelliJ: run `UserProductBaggageSystemApplication`, or
    - From terminal (with `JAVA_HOME` configured):
      ```bash
      ./mvnw spring-boot:run
      ```

4. **Explore & test endpoints in Swagger UI:**
   ```text
   http://localhost:8081/swagger-ui.html
   ```

## Running Automated Tests
- In IntelliJ: **Maven → Lifecycle → `test`**, or
- From terminal:
  ```bash
  ./mvnw test
  ```

## API Endpoints

| Operation | Method & Path | Status |
| :--- | :--- | :--- |
| Register user | `POST /api/v1/users` | `201 Created` |
| List all users | `GET /api/v1/users` | `200 OK` |
| Get user by ID | `GET /api/v1/users/{userId}` | `200 OK` |
| Get all baggage for a user | `GET /api/v1/users/{userId}/baggage` | `200 OK` |
| Check in baggage | `POST /api/v1/baggage` | `201 Created` |
| Get baggage by claim ID | `GET /api/v1/baggage/{claimId}` | `200 OK` |
| Search & filter baggage (paginated) | `GET /api/v1/baggage?status=&location=&userId=&page=0&size=10` | `200 OK` |
| Get baggage status | `GET /api/v1/baggage/{claimId}/status` | `200 OK` |
| Update baggage status | `PATCH /api/v1/baggage/{claimId}/status` | `200 OK` |
| Get baggage location | `GET /api/v1/baggage/{claimId}/location` | `200 OK` |
| Update baggage location | `PATCH /api/v1/baggage/{claimId}/location` | `200 OK` |
| Get count summary by status | `GET /api/v1/baggage/summary` | `200 OK` |
| Claim / delete baggage | `DELETE /api/v1/baggage/{claimId}` | `204 No Content` |

## Testing the API with Postman

Base URL: **`http://localhost:8081`** *(Set header `Content-Type: application/json` for requests with a body.)*

1. **Register a user** — `POST /api/v1/users`
   ```json
   {
     "firstName": "Nirmalendu",
     "lastName": "Sarma",
     "email": "nirmalendu.sarma@gmail.com"
   }
   ```
   Copy the returned `userId` (e.g., `USR-XXXXXXXX`).

2. **Check in baggage** — `POST /api/v1/baggage`
   ```json
   {
     "userId": "USR-XXXXXXXX",
     "location": "Check-in Counter 3"
   }
   ```
   Copy the returned `claimId` (e.g., `BAG-XXXXXXXX`).

3. **Filter baggage** — `GET /api/v1/baggage?status=CHECKED_IN&page=0&size=10`

4. **Update baggage status** — `PATCH /api/v1/baggage/BAG-XXXXXXXX/status`
   ```json
   {
     "status": "IN_TRANSIT"
   }
   ```

5. **Update baggage location** — `PATCH /api/v1/baggage/BAG-XXXXXXXX/location`
   ```json
   {
     "location": "Terminal 2"
   }
   ```

6. **View status summary** — `GET /api/v1/baggage/summary`

7. **Claim / delete baggage** — `DELETE /api/v1/baggage/BAG-XXXXXXXX`

## Documentation
- **[Technical & Scalability Design](docs/DESIGN.md)** — Architecture, data model, key design trade-offs, and scalability evolution plan.
- **[AI-Assisted Development Process](docs/AI_USAGE.md)** — How AI tools were used, validated, modified, and evaluated during development.
- **[Postman API Output](docs/Postman/POSTMAN_OUTPUT.md)** - Screenshot all the endppoints with payload and output.

## Project Structure
```text
docs/
  DESIGN.md
  AI_USAGE.md
src/main/java/com/example/UserProductBaggageSystem/
  UserProductBaggageSystemApplication.java
  config/         OpenApiConfig
  controller/     UserController, BaggageController
  dto/            request & response Java records
  entity/         User, Baggage, BaggageStatus
  exception/      Custom exceptions & GlobalExceptionHandler
  mapper/         UserMapper, BaggageMapper
  repository/     UserRepository, BaggageRepository, specification/
  service/        UserService, BaggageService, impl/

src/test/java/com/example/UserProductBaggageSystem/
  service/        UserServiceImplTest, BaggageServiceImplTest
```

# EduSphere Project Documentation

## 1. Documentation Purpose

This document is the implementation-level reference for the EduSphere project. It is intended to:

- Explain what the system does and how modules fit together.
- Describe the backend request lifecycle and business flows end to end.
- Clarify how a frontend should be structured and integrated with this backend.
- Capture deployment, operations, configuration, and testing details.
- Highlight important constraints and risks that matter for production readiness.

Primary audiences:

- Backend engineers extending domain logic or APIs.
- Frontend engineers integrating role-based screens and workflows.
- DevOps/QA teams running, validating, and monitoring the stack.
- Project reviewers onboarding to the codebase quickly.

## 2. Project Overview

EduSphere is a role-based university operations backend built with Spring Boot. It supports:

- Authentication and JWT authorization.
- Academic workflows (students, courses, curricula, exams, grades, research, theses).
- Enrollment management.
- Compliance records and audits.
- Notifications (in-app persistence + async email/SMS channel dispatch).
- Reporting and dashboard KPIs.
- Administrative user and audit management.

This repository currently contains backend + infrastructure definitions only. There is no dedicated frontend application in this repository.

## 3. Technology Stack

- Language/runtime: Java 21
- Framework: Spring Boot 4.0.3
- Persistence: Spring Data JPA + PostgreSQL
- Migration: Flyway
- Security: Spring Security + JWT (JJWT 0.12.7)
- Validation: Jakarta Bean Validation
- Caching: Caffeine
- Async processing: Spring `@Async` + thread pool executor
- Mail: Spring Mail (optional runtime provider)
- API docs: Springdoc OpenAPI + Swagger UI
- API gateway/reverse proxy (containerized): Nginx
- Build: Maven
- Tests: JUnit 5, Spring Boot Test, H2 (test profile)

## 4. Repository Structure

Top-level:

- `src/main/java/com/example/EduSphere`: backend source
- `src/main/resources`: runtime configuration and DB migrations
- `src/test`: integration and context tests
- `docs`: project and API documentation
- `infra/nginx`: reverse-proxy configuration
- `Dockerfile`: API container build
- `docker-compose.yml`: local multi-container stack

Backend package structure:

- `api`: system and versioned REST controllers
- `auth`: auth controller/service, JWT provider/filter, user details service, DTOs
- `config`: security, CORS, async, cache, correlation/audit filters, bootstrap admin
- `domain/model`: JPA entities
- `domain/enums`: domain constants
- `repository`: JPA repositories
- `service`: business logic layer
- `notification`: pluggable notification channel dispatch/senders
- `common/exception`: centralized exception types and handler

## 5. Runtime Architecture

### 5.1 Logical Components

- Client (frontend/mobile/Postman)
- Optional Nginx API gateway (`:8081`)
- Spring Boot API (`:8080`)
- PostgreSQL (`:5432`)
- Optional external email/SMS providers

### 5.2 Request Path

1. Client sends request with optional `X-Correlation-Id` and `Authorization`.
2. `CorrelationIdFilter` sets correlation ID in response + MDC logging context.
3. Spring Security filter chain validates route access and JWT (if present).
4. Controller validates request DTO and calls service.
5. Service enforces business checks, saves through repositories, logs domain audit.
6. `RequestAuditFilter` writes a post-response `API_MUTATION` audit for successful mutating `/api/v1/**` calls (excluding auth endpoints, excluding 5xx).
7. Response returns in JSON (entities/maps or `ProblemDetail` for errors).

## 6. Security Model

### 6.1 Authentication

- Token type: Bearer JWT.
- Token subject: user email.
- Claims include: `role`, `userId`.
- Token expiration: configured by `jwt.expiration` (default 86,400,000 ms / 1 day).

### 6.2 Authorization Layers

- URL rules in `SecurityConfig`.
- Method-level rules via `@PreAuthorize` on controllers.
- Effective permissions are the intersection of both.

### 6.3 Public Endpoints

- `/api/v1/auth/**`
- `/api/v1/system/status`
- `/actuator/health`, `/actuator/info`
- `/swagger-ui.html`, `/swagger-ui/**`, `/api-docs/**`, `/v3/api-docs/**`

OpenAPI is enabled via `springdoc-openapi-starter-webmvc-ui` in `pom.xml`.

### 6.4 Role Summary

- `ADMIN`: full administrative and most workflow capabilities.
- `DEPARTMENT_HEAD`: workflow operations and dashboards.
- `FACULTY`: course/exam/grade/research actions.
- `STUDENT`: self registration/login, document upload, thesis submission, own app usage.
- `COMPLIANCE_OFFICER` and `REGULATOR`: compliance and audit access.

## 7. API Surface (Controller Endpoints)

Auth:

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`

System:

- `GET /api/v1/system/status`

Admin:

- `POST /api/v1/admin/users` (ADMIN)
- `GET /api/v1/admin/users` (ADMIN)
- `PATCH /api/v1/admin/users/{userId}` (ADMIN)
- `GET /api/v1/admin/audits` (ADMIN/COMPLIANCE_OFFICER/REGULATOR)

Workflow:

- `POST /api/v1/workflow/students` (ADMIN/DEPARTMENT_HEAD)
- `POST /api/v1/workflow/students/documents` (STUDENT/ADMIN/DEPARTMENT_HEAD)
- `PATCH /api/v1/workflow/students/documents/{documentId}/verify` (ADMIN/COMPLIANCE_OFFICER/DEPARTMENT_HEAD)
- `POST /api/v1/workflow/courses` (ADMIN/DEPARTMENT_HEAD/FACULTY)
- `POST /api/v1/workflow/curricula` (ADMIN/DEPARTMENT_HEAD/FACULTY)
- `POST /api/v1/workflow/faculties` (ADMIN/DEPARTMENT_HEAD)
- `POST /api/v1/workflow/workloads` (ADMIN/DEPARTMENT_HEAD)
- `POST /api/v1/workflow/exams` (ADMIN/DEPARTMENT_HEAD/FACULTY)
- `POST /api/v1/workflow/grades` (ADMIN/DEPARTMENT_HEAD/FACULTY)
- `GET /api/v1/workflow/grades/student/{studentId}` (ADMIN/DEPARTMENT_HEAD/FACULTY/STUDENT)
- `POST /api/v1/workflow/research-projects` (ADMIN/DEPARTMENT_HEAD/FACULTY)
- `POST /api/v1/workflow/theses` (ADMIN/DEPARTMENT_HEAD/FACULTY/STUDENT)
- `POST /api/v1/workflow/compliance-records` (ADMIN/COMPLIANCE_OFFICER/REGULATOR)
- `POST /api/v1/workflow/compliance-audits` (ADMIN/COMPLIANCE_OFFICER/REGULATOR)

Enrollment:

- `POST /api/v1/enrollments` (STUDENT/ADMIN/DEPARTMENT_HEAD)
- `GET /api/v1/enrollments?studentId=...|courseId=...` (any authenticated user)

Notifications:

- `POST /api/v1/notifications` (any authenticated user)
- `GET /api/v1/notifications/user/{userId}` (any authenticated user)

Reporting/Compliance:

- `GET /api/v1/reports/kpis` (ADMIN/DEPARTMENT_HEAD/COMPLIANCE_OFFICER/REGULATOR)
- `GET /api/v1/dashboard/overview` (ADMIN/DEPARTMENT_HEAD/COMPLIANCE_OFFICER/REGULATOR)
- `GET /api/v1/compliance/summary` (ADMIN/COMPLIANCE_OFFICER/REGULATOR)

Reference request/response examples are in `docs/API_USAGE.md`.

## 8. Business Flow Documentation

### 8.1 Auth and Session Flow

1. User registers (`STUDENT` only for self-registration).
2. Password is BCrypt-hashed and persisted.
3. Login authenticates through Spring AuthenticationManager.
4. JWT returned to client; client attaches token in `Authorization` header for protected endpoints.

### 8.2 Academic Workflow Flow

Recommended domain progression:

1. Create faculty/students.
2. Create course and curriculum.
3. Assign workload.
4. Schedule exam.
5. Record grades.
6. Create research project / submit thesis.
7. Create compliance records/audits around activities.

Each write operation records an action via `AuditService`, and many workflow writes evict KPI/compliance caches.

### 8.3 Enrollment Flow

1. Enrollment request arrives with student/course/semester.
2. Service rejects duplicates (`student + course + semester` unique rule).
3. Service validates student/course existence.
4. Enrollment persisted with `enrolledDate = now`.
5. Audit log entry written.

### 8.4 Notification Flow

1. Notification is persisted as in-app record.
2. Async dispatcher fans out to `EMAIL` and/or `SMS` channels if requested.
3. `IN_APP` is represented by DB persistence; dispatcher intentionally skips external send for it.
4. If email provider is absent, email send is simulated via log.

### 8.5 Reporting and Compliance Flow

- KPI and compliance summary endpoints aggregate repository counts and percentages.
- Results are cached for 30 seconds (`kpis`, `complianceSummary`).
- Mutating workflow operations evict those caches globally.
- Optional `universityId` query parameter scopes metrics.

## 9. Data Model and Persistence

Base entity contract (`BaseEntity`):

- `id` UUID
- `status` (`ACTIVE` default)
- `universityId` (`UNIV-001` default)
- `createdAt`, `updatedAt`

Core entities:

- Identity and security: `AppUser`, `AuditLog`
- Academic: `Student`, `StudentDocument`, `Course`, `Curriculum`, `Faculty`, `Workload`, `Exam`, `Grade`, `ResearchProject`, `Thesis`, `Enrollment`
- Governance/reporting: `ComplianceRecord`, `ComplianceAudit`, `Notification`, `ReportRecord`

Migrations:

- `V1__init_schema.sql`: creates all base tables and indexes.
- `V2__add_university_id.sql`: adds multi-university column + indexes.

## 10. Frontend Structure and Integration Guide

There is no frontend implementation in this repository. For a web frontend, use a role-driven structure like:

```text
frontend/
  src/
    app/
      routes/
      auth/
      dashboard/
      workflow/
      admin/
      compliance/
      notifications/
    api/
      client.ts
      auth.api.ts
      workflow.api.ts
      admin.api.ts
      reports.api.ts
    state/
    components/
    pages/
```

Frontend responsibilities:

- Authenticate via `/api/v1/auth/login`, store JWT securely, attach it on protected calls.
- Handle `ProblemDetail` error shape uniformly (`title`, `status`, `detail`, `timestamp`).
- Apply route guards by role claim.
- Separate role-specific navigation:
  - Student: profile/docs/thesis/notifications.
  - Faculty: courses/exams/grades/research.
  - Department head: planning + approvals + dashboards.
  - Admin: user management + full workflow + audits.
  - Compliance/regulator: compliance summary + audits.
- Use correlation ID per request for observability (`X-Correlation-Id`).
- Re-fetch KPI/compliance widgets after writes that affect metrics.

Frontend screen-to-API mapping (minimum):

- Auth pages: `/auth/register`, `/auth/login`
- Dashboard: `/dashboard/overview`, `/reports/kpis`
- Enrollment UI: `/enrollments`
- Workflow UI: `/workflow/*`
- Admin UI: `/admin/users`, `/admin/audits`
- Compliance UI: `/compliance/summary`, `/workflow/compliance-*`
- Notification center: `/notifications`, `/notifications/user/{userId}`

## 11. Configuration and Environment

Main config file: `src/main/resources/application.yaml`

Key areas:

- Server: port `8080`, response compression.
- Data source: PostgreSQL + Hikari pool.
- JPA: `ddl-auto=validate`, SQL logging enabled.
- Flyway: enabled, migration location configured.
- JWT: secret and expiry.
- Springdoc: custom docs path and UI path, with Data REST/HATEOAS disabled in generated spec (`springdoc.enable-data-rest=false`, `springdoc.enable-hateoas=false`).
- Pagination defaults.
- CORS: currently open to all origins/headers/methods.
- Actuator: health/info/metrics exposed.
- Bootstrap admin: optional startup admin via config/env.

Important environment variables (see `docker-compose.yml`):

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET`
- `APP_BOOTSTRAP_ADMIN_EMAIL`
- `APP_BOOTSTRAP_ADMIN_PASSWORD`

## 12. Running the Project

### 12.1 Local (without Docker)

1. Start PostgreSQL and create database/user matching `application.yaml` (or override via env vars).
2. Run:

```bash
./mvnw spring-boot:run
```

3. API base URL: `http://localhost:8080/api/v1`

### 12.2 Docker Compose

1. Run:

```bash
docker compose up --build
```

2. Services:
- Postgres: `localhost:5432`
- API gateway (Nginx): `localhost:8081` proxying to API

## 13. Testing

Tests currently present:

- `EduSphereApplicationTests`: context load smoke test.
- `SecurityWorkflowIntegrationTests`: auth/workflow/audit integration checks using random port and H2.

Test config:

- `src/test/resources/application.yaml` uses in-memory H2 in PostgreSQL compatibility mode.
- Flyway disabled in tests; schema generated with Hibernate `create-drop`.

## 14. Observability and Operational Behavior

- Correlation IDs are generated or propagated via `X-Correlation-Id`.
- Console log pattern includes correlation ID from MDC.
- Request mutation auditing:
  - business-level audits in service methods
  - request-level `API_MUTATION` audits via `RequestAuditFilter`
- Actuator endpoints exposed: health, info, metrics.
- Nginx gateway includes request-rate limiting (`30r/s`, burst `100`).
- Centralized exception handling returns `ProblemDetail` payloads for validation/business errors, access denial, unknown routes, and generic server failures.

## 15. Important Notes and Known Gaps

- No frontend code exists in this repo; frontend must be developed separately.
- CORS is fully open (`*`), suitable for dev, not ideal for production.
- JWT uses a static secret config by default; production must supply strong secret management.
- No refresh token/session revocation mechanism currently.
- Several repositories are annotated with `@RepositoryRestResource` and may expose Spring Data REST endpoints under `/api/v1/*`; this should be reviewed if strict API surface control is required.
- Multi-university support is soft-scoped by `universityId`; cross-entity consistency checks are limited and should be strengthened for strict tenant isolation.

## 16. Documentation Map

- Detailed architecture and flow: `docs/PROJECT_DOCUMENTATION.md` (this file)
- Endpoint examples and payloads: `docs/API_USAGE.md`

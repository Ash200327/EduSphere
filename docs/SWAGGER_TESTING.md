# EduSphere Endpoint Testing Guide (Swagger UI)

Use this guide to validate all endpoints from Swagger UI in the same order as `docs/ENDPOINT_TESTING.md`.

For sample request payloads, use `docs/API_USAGE.md`.

## 1. Start Backend

```powershell
cd D:\EduSphere
$env:APP_BOOTSTRAP_ADMIN_EMAIL="admin@edusphere.local"
$env:APP_BOOTSTRAP_ADMIN_PASSWORD="Admin@12345"
.\mvnw.cmd clean spring-boot:run "-Dspring-boot.run.arguments=--server.port=8082"
```

Open:
- Swagger UI: `http://localhost:8082/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8082/api-docs`

## 2. Auth in Swagger UI

1. First call `POST /api/v1/auth/login` with bootstrap admin credentials.
2. Copy `token` from response.
3. Click `Authorize` (top-right lock icon), set:
`Bearer <token>`
4. Click `Authorize` and close popup.

If `Authorize` button is not visible in your Swagger UI, you can still test public endpoints there, but protected endpoints should be tested via Postman (`docs/ENDPOINT_TESTING.md`).

## 3. Test Data You Should Capture

From responses, note these IDs for later requests:
- `adminUserId`, `deptHeadUserId`, `facultyUserId`, `studentUserId`, `complianceUserId`, `regulatorUserId`
- `studentId`, `documentId`, `courseId`, `facultyId`, `examId`

## 4. Public Endpoints (No Token)

1. `GET /api/v1/system/status` -> expect `200`
2. `GET /actuator/health` -> expect `200`

## 5. Auth Endpoints

1. `POST /api/v1/auth/register` (create a student app user) -> expect `201`
2. `POST /api/v1/auth/login` for each test user role -> expect `200`

After each login, replace token in `Authorize` when testing role-specific endpoints.

## 6. Admin Endpoints

Use ADMIN token.

1. `POST /api/v1/admin/users` (create users for roles: `DEPARTMENT_HEAD`, `FACULTY`, `COMPLIANCE_OFFICER`, `REGULATOR`) -> expect `201`
2. `GET /api/v1/admin/users` -> expect `200`
3. `PATCH /api/v1/admin/users/{userId}` -> expect `200`
4. `GET /api/v1/admin/audits` -> expect `200` (also allowed for `COMPLIANCE_OFFICER`, `REGULATOR`)

## 7. Workflow Endpoints

Run in this order so IDs exist for later operations.

1. `POST /api/v1/workflow/students` (`ADMIN` or `DEPARTMENT_HEAD`) -> `201`
2. `POST /api/v1/workflow/students/documents` (`STUDENT` or `ADMIN` or `DEPARTMENT_HEAD`) -> `201`
3. `PATCH /api/v1/workflow/students/documents/{documentId}/verify` (`ADMIN` or `COMPLIANCE_OFFICER` or `DEPARTMENT_HEAD`) -> `200`
4. `POST /api/v1/workflow/courses` (`ADMIN` or `DEPARTMENT_HEAD` or `FACULTY`) -> `201`
5. `POST /api/v1/workflow/curricula` (`ADMIN` or `DEPARTMENT_HEAD` or `FACULTY`) -> `201`
6. `POST /api/v1/workflow/faculties` (`ADMIN` or `DEPARTMENT_HEAD`) -> `201`
7. `POST /api/v1/workflow/workloads` (`ADMIN` or `DEPARTMENT_HEAD`) -> `201`
8. `POST /api/v1/workflow/exams` (`ADMIN` or `DEPARTMENT_HEAD` or `FACULTY`) -> `201`
9. `POST /api/v1/workflow/grades` (`ADMIN` or `DEPARTMENT_HEAD` or `FACULTY`) -> `201`
10. `GET /api/v1/workflow/grades/student/{studentId}` (`ADMIN`, `DEPARTMENT_HEAD`, `FACULTY`, `STUDENT`) -> `200`
11. `POST /api/v1/workflow/research-projects` (`ADMIN` or `DEPARTMENT_HEAD` or `FACULTY`) -> `201`
12. `POST /api/v1/workflow/theses` (`ADMIN` or `DEPARTMENT_HEAD` or `FACULTY` or `STUDENT`) -> `201`
13. `POST /api/v1/workflow/compliance-records` (`ADMIN` or `COMPLIANCE_OFFICER` or `REGULATOR`) -> `201`
14. `POST /api/v1/workflow/compliance-audits` (`ADMIN` or `COMPLIANCE_OFFICER` or `REGULATOR`) -> `201`

## 8. Enrollment and Notification Endpoints

1. `POST /api/v1/enrollments` (`STUDENT` or `ADMIN` or `DEPARTMENT_HEAD`) -> `201`
2. `GET /api/v1/enrollments?studentId={studentId}` -> `200`
3. `POST /api/v1/notifications` (authenticated) -> `201`
4. `GET /api/v1/notifications/user/{userId}` (authenticated) -> `200`

## 9. Dashboard / Reporting / Compliance Endpoints

1. `GET /api/v1/reports/kpis` (`ADMIN`, `DEPARTMENT_HEAD`, `COMPLIANCE_OFFICER`, `REGULATOR`) -> `200`
2. `GET /api/v1/dashboard/overview` (`ADMIN`, `DEPARTMENT_HEAD`, `COMPLIANCE_OFFICER`, `REGULATOR`) -> `200`
3. `GET /api/v1/compliance/summary` (`ADMIN`, `COMPLIANCE_OFFICER`, `REGULATOR`) -> `200`

## 10. Negative Security Checks

Switch token and verify:

1. Call `POST /api/v1/admin/users` with STUDENT token -> `403`
2. Call `POST /api/v1/workflow/students` with STUDENT token -> `403`
3. Remove token and call protected endpoint -> `401`
4. Send invalid body on protected endpoint -> `400`

## 11. Done Criteria

Testing in Swagger is complete when:

1. All endpoints above return expected status codes.
2. IDs created in earlier calls are accepted by dependent calls.
3. Role restrictions produce correct `401/403`.
4. Backend logs show no unexpected stack traces during valid flows.

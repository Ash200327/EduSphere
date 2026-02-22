# EduSphere Endpoint Testing Guide (Postman)

Use this guide to validate all current backend endpoints end-to-end.

Related reference with richer payload examples: `docs/API_USAGE.md`
Swagger equivalent of this guide: `docs/SWAGGER_TESTING.md`

## 1. Pre-Run Setup

1. Start PostgreSQL and ensure migrations are applied.
2. Start backend:
```powershell
cd D:\EduSphere
$env:APP_BOOTSTRAP_ADMIN_EMAIL="admin@edusphere.local"
$env:APP_BOOTSTRAP_ADMIN_PASSWORD="Admin@12345"
.\mvnw.cmd clean spring-boot:run "-Dspring-boot.run.arguments=--server.port=8082"
```
3. In Postman, create environment variables:
- `baseUrl` = `http://localhost:8082`
- `adminToken`, `deptHeadToken`, `facultyToken`, `studentToken`, `complianceToken`, `regulatorToken`
- `adminUserId`, `deptHeadUserId`, `facultyUserId`, `studentUserId`, `complianceUserId`, `regulatorUserId`
- `studentId`, `documentId`, `courseId`, `facultyId`, `examId`

## 2. Quick Auth Rules

- Public endpoints: `/actuator/health`, `/api/v1/system/status`, `/api/v1/auth/*`, swagger endpoints.
- All other `/api/v1/**` endpoints require JWT.
- Role checks are enforced by `SecurityConfig` + `@PreAuthorize`.

## 3. Smoke Checks (Public)

1. `GET {{baseUrl}}/actuator/health` -> expect `200`.
2. `GET {{baseUrl}}/api/v1/system/status` -> expect `200`.

## 4. Bootstrap Admin Login

1. Request:
`POST {{baseUrl}}/api/v1/auth/login`
```json
{
  "email": "admin@edusphere.local",
  "password": "Admin@12345"
}
```
2. Expect `200`.
3. Save `token` as `adminToken`, `userId` as `adminUserId`.

## 5. Create Test Users (Admin Endpoint)

Create one user per role using:
`POST {{baseUrl}}/api/v1/admin/users`

Header:
- `Authorization: Bearer {{adminToken}}`
- `Content-Type: application/json`

Sample bodies:
```json
{
  "name": "Dept Head User",
  "email": "dept.head@edusphere.local",
  "phone": "9000000001",
  "password": "Password@123",
  "role": "DEPARTMENT_HEAD",
  "universityId": "UNIV-001"
}
```
```json
{
  "name": "Faculty User",
  "email": "faculty.user@edusphere.local",
  "phone": "9000000002",
  "password": "Password@123",
  "role": "FACULTY",
  "universityId": "UNIV-001"
}
```
```json
{
  "name": "Compliance User",
  "email": "compliance.user@edusphere.local",
  "phone": "9000000003",
  "password": "Password@123",
  "role": "COMPLIANCE_OFFICER",
  "universityId": "UNIV-001"
}
```
```json
{
  "name": "Regulator User",
  "email": "regulator.user@edusphere.local",
  "phone": "9000000004",
  "password": "Password@123",
  "role": "REGULATOR",
  "universityId": "UNIV-001"
}
```

Save created IDs to the corresponding `*UserId` variables.

## 6. Register Student App User

Request:
`POST {{baseUrl}}/api/v1/auth/register`
```json
{
  "name": "Student User",
  "email": "student.user@edusphere.local",
  "phone": "9000000005",
  "password": "Password@123",
  "role": "STUDENT",
  "universityId": "UNIV-001"
}
```
Expect `201`. Save `studentUserId`.

## 7. Login All Roles and Save Tokens

For each email/password above call:
`POST {{baseUrl}}/api/v1/auth/login`

Save tokens:
- dept head -> `deptHeadToken`
- faculty -> `facultyToken`
- student -> `studentToken`
- compliance -> `complianceToken`
- regulator -> `regulatorToken`

## 8. Workflow End-to-End (Create Core Academic Data)

1. Create student profile:
`POST {{baseUrl}}/api/v1/workflow/students`
Role: `ADMIN` or `DEPARTMENT_HEAD`
```json
{
  "name": "Student Profile A",
  "dateOfBirth": "2004-08-17",
  "gender": "F",
  "address": "Boston, MA",
  "contactInfo": "+15551234567",
  "enrollmentDate": "2026-01-10",
  "universityId": "UNIV-001"
}
```
Expect `201`. Save `studentId`.

2. Upload student document:
`POST {{baseUrl}}/api/v1/workflow/students/documents`
Role: `STUDENT` or `ADMIN` or `DEPARTMENT_HEAD`
```json
{
  "studentId": "{{studentId}}",
  "docType": "ID_PROOF",
  "fileUri": "s3://docs/student-id.pdf",
  "universityId": "UNIV-001"
}
```
Expect `201`. Save `documentId`.

3. Verify student document:
`PATCH {{baseUrl}}/api/v1/workflow/students/documents/{{documentId}}/verify`
Role: `ADMIN` or `COMPLIANCE_OFFICER` or `DEPARTMENT_HEAD`
```json
{
  "verificationStatus": "VERIFIED"
}
```
Expect `200`.

4. Create course:
`POST {{baseUrl}}/api/v1/workflow/courses`
Role: `ADMIN` or `DEPARTMENT_HEAD` or `FACULTY`
```json
{
  "title": "Distributed Systems",
  "departmentId": "CSE",
  "credits": 4,
  "duration": "16 weeks",
  "universityId": "UNIV-001"
}
```
Expect `201`. Save `courseId`.

5. Create curriculum:
`POST {{baseUrl}}/api/v1/workflow/curricula`
Role: `ADMIN` or `DEPARTMENT_HEAD` or `FACULTY`
```json
{
  "courseId": "{{courseId}}",
  "description": "Core distributed systems curriculum",
  "modulesJson": "[{\"name\":\"Consensus\"}]",
  "universityId": "UNIV-001"
}
```
Expect `201`.

6. Create faculty profile:
`POST {{baseUrl}}/api/v1/workflow/faculties`
Role: `ADMIN` or `DEPARTMENT_HEAD`
```json
{
  "name": "Dr. Smith",
  "departmentId": "CSE",
  "position": "Professor",
  "joinDate": "2020-07-01",
  "universityId": "UNIV-001"
}
```
Expect `201`. Save `facultyId`.

7. Assign workload:
`POST {{baseUrl}}/api/v1/workflow/workloads`
Role: `ADMIN` or `DEPARTMENT_HEAD`
```json
{
  "facultyId": "{{facultyId}}",
  "courseId": "{{courseId}}",
  "hours": 40,
  "semester": "2026-Spring",
  "universityId": "UNIV-001"
}
```
Expect `201`.

8. Schedule exam:
`POST {{baseUrl}}/api/v1/workflow/exams`
Role: `ADMIN` or `DEPARTMENT_HEAD` or `FACULTY`
```json
{
  "courseId": "{{courseId}}",
  "type": "MIDTERM",
  "date": "2026-03-20",
  "universityId": "UNIV-001"
}
```
Expect `201`. Save `examId`.

9. Record grade:
`POST {{baseUrl}}/api/v1/workflow/grades`
Role: `ADMIN` or `DEPARTMENT_HEAD` or `FACULTY`
```json
{
  "examId": "{{examId}}",
  "studentId": "{{studentId}}",
  "score": 91,
  "grade": "A",
  "universityId": "UNIV-001"
}
```
Expect `201`.

10. Read student grades:
`GET {{baseUrl}}/api/v1/workflow/grades/student/{{studentId}}`
Role: `ADMIN`, `DEPARTMENT_HEAD`, `FACULTY`, `STUDENT`
Expect `200`.

11. Create research project:
`POST {{baseUrl}}/api/v1/workflow/research-projects`
Role: `ADMIN` or `DEPARTMENT_HEAD` or `FACULTY`
```json
{
  "title": "AI for Education Analytics",
  "facultyId": "{{facultyId}}",
  "studentId": "{{studentId}}",
  "startDate": "2026-02-10",
  "endDate": "2026-11-20",
  "universityId": "UNIV-001"
}
```
Expect `201`.

12. Submit thesis:
`POST {{baseUrl}}/api/v1/workflow/theses`
Role: `ADMIN` or `DEPARTMENT_HEAD` or `FACULTY` or `STUDENT`
```json
{
  "studentId": "{{studentId}}",
  "title": "Adaptive Learning Models",
  "supervisorId": "{{facultyId}}",
  "submissionDate": "2026-12-01",
  "universityId": "UNIV-001"
}
```
Expect `201`.

13. Create compliance record:
`POST {{baseUrl}}/api/v1/workflow/compliance-records`
Role: `ADMIN` or `COMPLIANCE_OFFICER` or `REGULATOR`
```json
{
  "entityId": "course:{{courseId}}",
  "type": "COURSE",
  "result": "COMPLIANT",
  "date": "2026-02-21",
  "notes": "Verified",
  "universityId": "UNIV-001"
}
```
Expect `201`.

14. Create compliance audit:
`POST {{baseUrl}}/api/v1/workflow/compliance-audits`
Role: `ADMIN` or `COMPLIANCE_OFFICER` or `REGULATOR`
```json
{
  "officerId": "{{complianceUserId}}",
  "scope": "Semester 1 review",
  "findings": "All checks passed",
  "date": "2026-02-21",
  "universityId": "UNIV-001"
}
```
Expect `201`.

## 9. Enrollment and Notifications

1. Enroll student:
`POST {{baseUrl}}/api/v1/enrollments`
Role: `STUDENT` or `ADMIN` or `DEPARTMENT_HEAD`
```json
{
  "studentId": "{{studentId}}",
  "courseId": "{{courseId}}",
  "semester": "2026-Spring"
}
```
Expect `201`.

2. List enrollments by student:
`GET {{baseUrl}}/api/v1/enrollments?studentId={{studentId}}`
Role: any authenticated user
Expect `200`.

3. Send notification:
`POST {{baseUrl}}/api/v1/notifications`
Role: any authenticated user
```json
{
  "userId": "{{studentUserId}}",
  "entityId": "course:{{courseId}}",
  "message": "Exam scheduled",
  "category": "EXAM",
  "channels": ["IN_APP"]
}
```
Expect `201`.

4. Fetch user notifications:
`GET {{baseUrl}}/api/v1/notifications/user/{{studentUserId}}`
Role: any authenticated user
Expect `200`.

## 10. Reports, Dashboard, Compliance Summary

1. `GET {{baseUrl}}/api/v1/reports/kpis?universityId=UNIV-001`
Role: `ADMIN`, `DEPARTMENT_HEAD`, `COMPLIANCE_OFFICER`, `REGULATOR`
Expect `200`.

2. `GET {{baseUrl}}/api/v1/dashboard/overview?universityId=UNIV-001`
Role: `ADMIN`, `DEPARTMENT_HEAD`, `COMPLIANCE_OFFICER`, `REGULATOR`
Expect `200`.

3. `GET {{baseUrl}}/api/v1/compliance/summary?universityId=UNIV-001`
Role: `ADMIN`, `COMPLIANCE_OFFICER`, `REGULATOR`
Expect `200`.

## 11. Admin Read APIs

1. List users:
`GET {{baseUrl}}/api/v1/admin/users?universityId=UNIV-001&page=0&size=20`
Role: `ADMIN`
Expect `200`.

2. List audits:
`GET {{baseUrl}}/api/v1/admin/audits?universityId=UNIV-001`
Role: `ADMIN`, `COMPLIANCE_OFFICER`, `REGULATOR`
Expect `200`.

## 12. Required Negative Tests

Run these once to verify security is correct:

1. Call `/api/v1/admin/users` with `studentToken` -> expect `403`.
2. Call `/api/v1/workflow/students` with `studentToken` -> expect `403`.
3. Call any protected endpoint without token -> expect `401`.
4. Send invalid body (missing required field) -> expect `400`.

## 13. Completion Criteria

Backend testing is complete when:

1. All steps above return expected status codes.
2. All saved IDs are reused successfully in dependent endpoints.
3. Negative tests produce the expected security/validation errors.
4. No server-side stacktrace appears in backend logs during normal valid flows.

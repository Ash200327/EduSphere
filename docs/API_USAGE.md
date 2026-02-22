# EduSphere Backend API Usage (Frontend Quick Guide)

For full project documentation (architecture, end-to-end flow, frontend structure guidance, deployment, and operational notes), see `docs/PROJECT_DOCUMENTATION.md`.
For complete Postman test sequencing (all endpoints, role tokens, expected status checks), see `docs/ENDPOINT_TESTING.md`.
For complete Swagger UI test sequencing (all endpoints, role/token switching flow), see `docs/SWAGGER_TESTING.md`.

Base URL: `http://localhost:8080/api/v1`
Gateway URL (Docker Compose): `http://localhost:8081/api/v1`

## 1. Common

- Content type: `application/json`
- Auth header for protected APIs:

```http
Authorization: Bearer <JWT_TOKEN>
```

- OpenAPI:
  - Swagger UI: `http://localhost:8080/swagger-ui.html`
  - OpenAPI JSON: `http://localhost:8080/api-docs`

- Common enum values:
  - `UserRole`: `STUDENT`, `FACULTY`, `DEPARTMENT_HEAD`, `ADMIN`, `COMPLIANCE_OFFICER`, `REGULATOR`
  - `EntityStatus`: `ACTIVE`, `INACTIVE`, `PENDING`, `COMPLETED`, `ARCHIVED`
  - `ExamType`: `MIDTERM`, `FINAL`, `QUIZ`, `PRACTICAL`
  - `DocumentType`: `ID_PROOF`, `TRANSCRIPT`, `CERTIFICATE`, `OTHER`
  - `VerificationStatus`: `PENDING`, `VERIFIED`, `REJECTED`
  - `ComplianceEntityType`: `COURSE`, `EXAM`, `RESEARCH`
  - `NotificationCategory`: `ENROLLMENT`, `COURSE`, `EXAM`, `RESEARCH`, `COMPLIANCE`
  - `AlertChannel`: `IN_APP`, `EMAIL`, `SMS`

---

## 2. Auth

### POST `/auth/register`

Request:
```json
{
  "name": "Asha Student",
  "email": "asha.student@edusphere.local",
  "phone": "+15550001001",
  "password": "Password@123",
  "role": "STUDENT",
  "universityId": "UNIV-001"
}
```

Response `201`:
```json
{
  "token": "eyJhbGciOi...",
  "userId": "8dbf4d0f-f75f-4fe2-b087-a95a7f7e2111",
  "name": "Asha Student",
  "role": "STUDENT"
}
```

### POST `/auth/login`

Request:
```json
{
  "email": "admin@edusphere.local",
  "password": "Admin@123"
}
```

Response `200`:
```json
{
  "token": "eyJhbGciOi...",
  "userId": "44b52d91-8a01-4f2b-b6d6-11371267c901",
  "name": "Admin",
  "role": "ADMIN"
}
```

---

## 3. System

### GET `/system/status`

Response `200`:
```json
{
  "service": "EduSphere Backend",
  "status": "UP",
  "timestamp": "2026-02-21T05:10:15.221Z"
}
```

---

## 4. Admin APIs

### POST `/admin/users` (ADMIN)

Request:
```json
{
  "name": "Dr. Rao",
  "email": "rao@edusphere.local",
  "phone": "+15550002001",
  "password": "Admin@1234",
  "role": "FACULTY",
  "universityId": "UNIV-001"
}
```

Response `201`:
```json
{
  "id": "1a1d44bb-12ca-4d9f-a5e6-5dcbf2e1174f",
  "name": "Dr. Rao",
  "email": "rao@edusphere.local",
  "phone": "+15550002001",
  "role": "FACULTY",
  "status": "ACTIVE",
  "universityId": "UNIV-001"
}
```

### GET `/admin/users?page=0&size=10&universityId=UNIV-001` (ADMIN)

Response `200` (Spring Page):
```json
{
  "content": [
    {
      "id": "1a1d44bb-12ca-4d9f-a5e6-5dcbf2e1174f",
      "name": "Dr. Rao",
      "email": "rao@edusphere.local",
      "phone": "+15550002001",
      "role": "FACULTY",
      "status": "ACTIVE",
      "universityId": "UNIV-001"
    }
  ],
  "page": {
    "size": 10,
    "number": 0,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

### PATCH `/admin/users/{userId}` (ADMIN)

Request:
```json
{
  "role": "DEPARTMENT_HEAD",
  "status": "ACTIVE"
}
```

Response `200`:
```json
{
  "id": "1a1d44bb-12ca-4d9f-a5e6-5dcbf2e1174f",
  "name": "Dr. Rao",
  "email": "rao@edusphere.local",
  "phone": "+15550002001",
  "role": "DEPARTMENT_HEAD",
  "status": "ACTIVE",
  "universityId": "UNIV-001"
}
```

### GET `/admin/audits?universityId=UNIV-001` (ADMIN/COMPLIANCE_OFFICER/REGULATOR)

Response `200`:
```json
[
  {
    "id": "5e3f8cdf-6176-48df-b27a-4e87995e9e9c",
    "status": "ACTIVE",
    "universityId": "UNIV-001",
    "createdAt": "2026-02-21T05:14:38.406Z",
    "updatedAt": "2026-02-21T05:14:38.406Z",
    "action": "API_MUTATION",
    "resource": "POST /api/v1/workflow/courses"
  }
]
```

Note: if `universityId` is not provided, backend defaults it to `UNIV-001`.

---

## 5. Enrollment

### POST `/enrollments`

Request:
```json
{
  "studentId": "b7cbcb88-c8ed-4ca8-9975-f2df9d4dbe3f",
  "courseId": "6ef70353-d286-4b57-b640-b5f09dc9f38d",
  "semester": "2026-Spring"
}
```

Response `201`:
```json
{
  "id": "0179778f-8ad0-4f8f-8284-75f3ec916de6",
  "status": "ACTIVE",
  "universityId": "UNIV-001",
  "semester": "2026-Spring",
  "enrolledDate": "2026-02-21"
}
```

### GET `/enrollments?studentId={studentId}` or `/enrollments?courseId={courseId}`

Response `200`:
```json
[
  {
    "id": "0179778f-8ad0-4f8f-8284-75f3ec916de6",
    "semester": "2026-Spring",
    "status": "ACTIVE",
    "universityId": "UNIV-001"
  }
]
```

---

## 6. Notifications

### POST `/notifications`

Request:
```json
{
  "userId": "44b52d91-8a01-4f2b-b6d6-11371267c901",
  "entityId": "course:6ef70353-d286-4b57-b640-b5f09dc9f38d",
  "message": "Course schedule updated",
  "category": "COURSE",
  "channels": ["IN_APP", "EMAIL", "SMS"]
}
```

Notes:
- `channels` is optional.
- If `channels` is omitted or empty, only in-app notification persistence happens.

Response `201`:
```json
{
  "id": "d10b68cd-faf8-4daa-bfb5-067bc9e5d430",
  "status": "ACTIVE",
  "universityId": "UNIV-001",
  "entityId": "course:6ef70353-d286-4b57-b640-b5f09dc9f38d",
  "message": "Course schedule updated",
  "category": "COURSE"
}
```

### GET `/notifications/user/{userId}`

Response `200`:
```json
[
  {
    "id": "d10b68cd-faf8-4daa-bfb5-067bc9e5d430",
    "entityId": "course:6ef70353-d286-4b57-b640-b5f09dc9f38d",
    "message": "Course schedule updated",
    "category": "COURSE",
    "status": "ACTIVE"
  }
]
```

---

## 7. Reporting / Dashboard / Compliance

### GET `/reports/kpis?universityId=UNIV-001`

Response `200`:
```json
{
  "scope": "UNIV-001",
  "students": 120,
  "courses": 35,
  "exams": 48,
  "activeResearchProjects": 12,
  "examPassPercentage": 89.58,
  "complianceAdherencePercentage": 95.00,
  "graduationRatePercentage": 82.35
}
```

Note: `universityId` is optional. If omitted, metrics are returned for `"GLOBAL"` scope.

### GET `/dashboard/overview?universityId=UNIV-001`

Response `200`:
```json
{
  "timestamp": "2026-02-21T05:18:52.410Z",
  "metrics": {
    "scope": "UNIV-001",
    "students": 120,
    "courses": 35,
    "exams": 48,
    "activeResearchProjects": 12,
    "examPassPercentage": 89.58,
    "complianceAdherencePercentage": 95.00,
    "graduationRatePercentage": 82.35
  }
}
```

Note: `universityId` is optional. If omitted, dashboard metrics are returned for `"GLOBAL"` scope.

### GET `/compliance/summary?universityId=UNIV-001`

Response `200`:
```json
{
  "scope": "UNIV-001",
  "totalRecords": 40,
  "compliantRecords": 38,
  "nonCompliantRecords": 2,
  "recentAudits": [
    {
      "id": "f92710aa-e1eb-4ed6-92a4-3f4f583f65b4",
      "scope": "Semester 1 compliance review"
    }
  ]
}
```

Note: `universityId` is optional. If omitted, summary is returned for `"GLOBAL"` scope.

---

## 8. Academic Workflow Endpoints

All endpoints below require `Authorization: Bearer <token>` and role checks are enforced server-side.

### 8.1 POST `/workflow/students`

Request:
```json
{
  "name": "Student One",
  "dateOfBirth": "2004-08-17",
  "gender": "F",
  "address": "Boston, MA",
  "contactInfo": "+15551234567",
  "enrollmentDate": "2026-01-10",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "b7cbcb88-c8ed-4ca8-9975-f2df9d4dbe3f",
  "name": "Student One",
  "status": "ACTIVE",
  "universityId": "UNIV-001"
}
```

### 8.2 POST `/workflow/students/documents`

Request:
```json
{
  "studentId": "b7cbcb88-c8ed-4ca8-9975-f2df9d4dbe3f",
  "docType": "ID_PROOF",
  "fileUri": "s3://docs/student1-id.pdf",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "5f4f1f74-aebb-4e8e-80f2-3f68f7643807",
  "docType": "ID_PROOF",
  "verificationStatus": "PENDING",
  "status": "ACTIVE"
}
```

### 8.3 PATCH `/workflow/students/documents/{documentId}/verify`

Request:
```json
{
  "verificationStatus": "VERIFIED"
}
```
Response `200`:
```json
{
  "id": "5f4f1f74-aebb-4e8e-80f2-3f68f7643807",
  "verificationStatus": "VERIFIED"
}
```

### 8.4 POST `/workflow/courses`

Request:
```json
{
  "title": "Distributed Systems",
  "departmentId": "CSE",
  "credits": 4,
  "duration": "16 weeks",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "6ef70353-d286-4b57-b640-b5f09dc9f38d",
  "title": "Distributed Systems",
  "status": "ACTIVE"
}
```

### 8.5 POST `/workflow/curricula`

Request:
```json
{
  "courseId": "6ef70353-d286-4b57-b640-b5f09dc9f38d",
  "description": "Core distributed systems curriculum",
  "modulesJson": "[{\"name\":\"Consensus\"}]",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "d11636af-6aeb-4adf-a5f7-4630fcbe53c7",
  "description": "Core distributed systems curriculum",
  "status": "ACTIVE"
}
```

### 8.6 POST `/workflow/faculties`

Request:
```json
{
  "name": "Dr. Smith",
  "departmentId": "CSE",
  "position": "Professor",
  "joinDate": "2020-07-01",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "1e1b2de5-9037-42c4-a036-61f97fc6f9d3",
  "name": "Dr. Smith",
  "status": "ACTIVE"
}
```

### 8.7 POST `/workflow/workloads`

Request:
```json
{
  "facultyId": "1e1b2de5-9037-42c4-a036-61f97fc6f9d3",
  "courseId": "6ef70353-d286-4b57-b640-b5f09dc9f38d",
  "hours": 40,
  "semester": "2026-Spring",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "d5f3b620-f4ef-44cc-9d31-01b3585ca903",
  "semester": "2026-Spring",
  "hours": 40,
  "status": "ACTIVE"
}
```

### 8.8 POST `/workflow/exams`

Request:
```json
{
  "courseId": "6ef70353-d286-4b57-b640-b5f09dc9f38d",
  "type": "MIDTERM",
  "date": "2026-03-20",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "4c88c59e-3df0-4df7-8f61-15bcf1a8c777",
  "type": "MIDTERM",
  "date": "2026-03-20"
}
```

### 8.9 POST `/workflow/grades`

Request:
```json
{
  "examId": "4c88c59e-3df0-4df7-8f61-15bcf1a8c777",
  "studentId": "b7cbcb88-c8ed-4ca8-9975-f2df9d4dbe3f",
  "score": 91,
  "grade": "A",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "7eb9165d-9700-4eb4-bbc7-c6623f4d947f",
  "score": 91.0,
  "grade": "A"
}
```

### 8.10 GET `/workflow/grades/student/{studentId}`

Response `200`:
```json
[
  {
    "id": "7eb9165d-9700-4eb4-bbc7-c6623f4d947f",
    "score": 91.0,
    "grade": "A"
  }
]
```

### 8.11 POST `/workflow/research-projects`

Request:
```json
{
  "title": "AI for Education Analytics",
  "facultyId": "1e1b2de5-9037-42c4-a036-61f97fc6f9d3",
  "studentId": "b7cbcb88-c8ed-4ca8-9975-f2df9d4dbe3f",
  "startDate": "2026-02-10",
  "endDate": "2026-11-20",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "c2117710-6d0f-4137-b9d0-613ebad4a614",
  "title": "AI for Education Analytics",
  "status": "ACTIVE"
}
```

### 8.12 POST `/workflow/theses`

Request:
```json
{
  "studentId": "b7cbcb88-c8ed-4ca8-9975-f2df9d4dbe3f",
  "title": "Adaptive Learning Models",
  "supervisorId": "1e1b2de5-9037-42c4-a036-61f97fc6f9d3",
  "submissionDate": "2026-12-01",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "1027d53c-7d57-40d0-b2ed-1bf510764ea8",
  "title": "Adaptive Learning Models",
  "submissionDate": "2026-12-01"
}
```

### 8.13 POST `/workflow/compliance-records`

Request:
```json
{
  "entityId": "course:6ef70353-d286-4b57-b640-b5f09dc9f38d",
  "type": "COURSE",
  "result": "COMPLIANT",
  "date": "2026-02-21",
  "notes": "Course metadata and syllabus verified.",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "1d756044-f2cb-4dc2-b4a2-e9f3d4f7af8a",
  "type": "COURSE",
  "result": "COMPLIANT"
}
```

### 8.14 POST `/workflow/compliance-audits`

Request:
```json
{
  "officerId": "44b52d91-8a01-4f2b-b6d6-11371267c901",
  "scope": "Semester 1 compliance review",
  "findings": "All core checks passed.",
  "date": "2026-02-21",
  "universityId": "UNIV-001"
}
```
Response `201`:
```json
{
  "id": "f92710aa-e1eb-4ed6-92a4-3f4f583f65b4",
  "scope": "Semester 1 compliance review",
  "status": "ACTIVE"
}
```

---

## 9. Error Response Shape

Validation/business/security errors return `ProblemDetail` style JSON.

Common cases:
- `400`: validation or business request errors.
- `403`: access denied.
- `404`: domain/resource not found and unknown route/path.
- `5xx`: unexpected server-side failures.

Example `400`:
```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Email is already registered",
  "timestamp": "2026-02-21T05:30:12.003Z"
}
```

---

## 10. Quick Frontend Flow

1. Login via `/auth/login` and store token.
2. Call protected APIs with `Authorization: Bearer <token>`.
3. Use `/reports/kpis` + `/dashboard/overview` for dashboards.
4. Use `/workflow/*` for business actions.
5. Use `/notifications` for alert dispatch and `/notifications/user/{id}` for inbox UI.
6. Use `/admin/users` and `/admin/audits` in admin/compliance screens.

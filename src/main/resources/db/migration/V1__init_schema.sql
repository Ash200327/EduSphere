CREATE TABLE IF NOT EXISTS app_users (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    name VARCHAR(255) NOT NULL,
    user_role VARCHAR(64) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    name VARCHAR(255) NOT NULL,
    date_of_birth DATE,
    gender VARCHAR(64),
    address VARCHAR(255),
    contact_info VARCHAR(255) NOT NULL,
    enrollment_date DATE
);

CREATE TABLE IF NOT EXISTS courses (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    title VARCHAR(255) NOT NULL,
    department_id VARCHAR(255) NOT NULL,
    credits INTEGER,
    duration VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS faculties (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    name VARCHAR(255) NOT NULL,
    department_id VARCHAR(255) NOT NULL,
    position VARCHAR(255),
    join_date DATE
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    user_id UUID NOT NULL REFERENCES app_users(id),
    action VARCHAR(255) NOT NULL,
    resource VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS student_documents (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    student_id UUID NOT NULL REFERENCES students(id),
    doc_type VARCHAR(64) NOT NULL,
    file_uri VARCHAR(255) NOT NULL,
    uploaded_date DATE,
    verification_status VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS curricula (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    course_id UUID NOT NULL REFERENCES courses(id),
    description VARCHAR(1000) NOT NULL,
    modules_json TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS workloads (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    faculty_id UUID NOT NULL REFERENCES faculties(id),
    course_id UUID NOT NULL REFERENCES courses(id),
    hours INTEGER,
    semester VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS exams (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    course_id UUID NOT NULL REFERENCES courses(id),
    type VARCHAR(64) NOT NULL,
    date DATE
);

CREATE TABLE IF NOT EXISTS grades (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    exam_id UUID NOT NULL REFERENCES exams(id),
    student_id UUID NOT NULL REFERENCES students(id),
    score DOUBLE PRECISION,
    grade VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS research_projects (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    title VARCHAR(255) NOT NULL,
    faculty_id UUID NOT NULL REFERENCES faculties(id),
    student_id UUID NOT NULL REFERENCES students(id),
    start_date DATE,
    end_date DATE
);

CREATE TABLE IF NOT EXISTS theses (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    student_id UUID NOT NULL REFERENCES students(id),
    title VARCHAR(255) NOT NULL,
    supervisor_id UUID NOT NULL REFERENCES faculties(id),
    submission_date DATE
);

CREATE TABLE IF NOT EXISTS compliance_records (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    entity_id VARCHAR(255) NOT NULL,
    type VARCHAR(64) NOT NULL,
    result VARCHAR(255) NOT NULL,
    date DATE,
    notes VARCHAR(1000)
);

CREATE TABLE IF NOT EXISTS compliance_audits (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    officer_id UUID NOT NULL REFERENCES app_users(id),
    scope VARCHAR(255) NOT NULL,
    findings VARCHAR(2000),
    date DATE
);

CREATE TABLE IF NOT EXISTS reports (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    scope VARCHAR(64) NOT NULL,
    metrics TEXT NOT NULL,
    generated_date DATE
);

CREATE TABLE IF NOT EXISTS notifications (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    user_id UUID NOT NULL REFERENCES app_users(id),
    entity_id VARCHAR(255) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    category VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS enrollments (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    student_id UUID NOT NULL REFERENCES students(id),
    course_id UUID NOT NULL REFERENCES courses(id),
    semester VARCHAR(255) NOT NULL,
    enrolled_date DATE NOT NULL,
    CONSTRAINT uq_enrollment UNIQUE (student_id, course_id, semester)
);

CREATE INDEX IF NOT EXISTS idx_student_documents_student_id ON student_documents(student_id);
CREATE INDEX IF NOT EXISTS idx_curricula_course_id ON curricula(course_id);
CREATE INDEX IF NOT EXISTS idx_workloads_faculty_id ON workloads(faculty_id);
CREATE INDEX IF NOT EXISTS idx_workloads_course_id ON workloads(course_id);
CREATE INDEX IF NOT EXISTS idx_exams_course_id ON exams(course_id);
CREATE INDEX IF NOT EXISTS idx_grades_exam_id ON grades(exam_id);
CREATE INDEX IF NOT EXISTS idx_grades_student_id ON grades(student_id);
CREATE INDEX IF NOT EXISTS idx_research_projects_faculty_id ON research_projects(faculty_id);
CREATE INDEX IF NOT EXISTS idx_research_projects_student_id ON research_projects(student_id);
CREATE INDEX IF NOT EXISTS idx_theses_student_id ON theses(student_id);
CREATE INDEX IF NOT EXISTS idx_notifications_user_id ON notifications(user_id);
CREATE INDEX IF NOT EXISTS idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_compliance_audits_officer_id ON compliance_audits(officer_id);

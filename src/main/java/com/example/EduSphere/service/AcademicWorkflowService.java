package com.example.EduSphere.service;

import com.example.EduSphere.api.v1.workflow.ComplianceAuditCreateRequest;
import com.example.EduSphere.api.v1.workflow.ComplianceRecordCreateRequest;
import com.example.EduSphere.api.v1.workflow.CourseCreateRequest;
import com.example.EduSphere.api.v1.workflow.CurriculumCreateRequest;
import com.example.EduSphere.api.v1.workflow.ExamScheduleRequest;
import com.example.EduSphere.api.v1.workflow.FacultyCreateRequest;
import com.example.EduSphere.api.v1.workflow.GradeRecordRequest;
import com.example.EduSphere.api.v1.workflow.ResearchProjectCreateRequest;
import com.example.EduSphere.api.v1.workflow.StudentDocumentCreateRequest;
import com.example.EduSphere.api.v1.workflow.StudentRegistrationRequest;
import com.example.EduSphere.api.v1.workflow.ThesisSubmitRequest;
import com.example.EduSphere.api.v1.workflow.WorkloadAssignRequest;
import com.example.EduSphere.common.exception.ResourceNotFoundException;
import com.example.EduSphere.domain.enums.VerificationStatus;
import com.example.EduSphere.domain.model.AppUser;
import com.example.EduSphere.domain.model.BaseEntity;
import com.example.EduSphere.domain.model.ComplianceAudit;
import com.example.EduSphere.domain.model.ComplianceRecord;
import com.example.EduSphere.domain.model.Course;
import com.example.EduSphere.domain.model.Curriculum;
import com.example.EduSphere.domain.model.Exam;
import com.example.EduSphere.domain.model.Faculty;
import com.example.EduSphere.domain.model.Grade;
import com.example.EduSphere.domain.model.ResearchProject;
import com.example.EduSphere.domain.model.Student;
import com.example.EduSphere.domain.model.StudentDocument;
import com.example.EduSphere.domain.model.Thesis;
import com.example.EduSphere.domain.model.Workload;
import com.example.EduSphere.repository.AppUserRepository;
import com.example.EduSphere.repository.ComplianceAuditRepository;
import com.example.EduSphere.repository.ComplianceRecordRepository;
import com.example.EduSphere.repository.CourseRepository;
import com.example.EduSphere.repository.CurriculumRepository;
import com.example.EduSphere.repository.ExamRepository;
import com.example.EduSphere.repository.FacultyRepository;
import com.example.EduSphere.repository.GradeRepository;
import com.example.EduSphere.repository.ResearchProjectRepository;
import com.example.EduSphere.repository.StudentDocumentRepository;
import com.example.EduSphere.repository.StudentRepository;
import com.example.EduSphere.repository.ThesisRepository;
import com.example.EduSphere.repository.WorkloadRepository;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AcademicWorkflowService {

    private final StudentRepository studentRepository;
    private final StudentDocumentRepository studentDocumentRepository;
    private final CourseRepository courseRepository;
    private final CurriculumRepository curriculumRepository;
    private final FacultyRepository facultyRepository;
    private final WorkloadRepository workloadRepository;
    private final ExamRepository examRepository;
    private final GradeRepository gradeRepository;
    private final ResearchProjectRepository researchProjectRepository;
    private final ThesisRepository thesisRepository;
    private final ComplianceRecordRepository complianceRecordRepository;
    private final ComplianceAuditRepository complianceAuditRepository;
    private final AppUserRepository appUserRepository;
    private final AuditService auditService;

    public AcademicWorkflowService(
        StudentRepository studentRepository,
        StudentDocumentRepository studentDocumentRepository,
        CourseRepository courseRepository,
        CurriculumRepository curriculumRepository,
        FacultyRepository facultyRepository,
        WorkloadRepository workloadRepository,
        ExamRepository examRepository,
        GradeRepository gradeRepository,
        ResearchProjectRepository researchProjectRepository,
        ThesisRepository thesisRepository,
        ComplianceRecordRepository complianceRecordRepository,
        ComplianceAuditRepository complianceAuditRepository,
        AppUserRepository appUserRepository,
        AuditService auditService
    ) {
        this.studentRepository = studentRepository;
        this.studentDocumentRepository = studentDocumentRepository;
        this.courseRepository = courseRepository;
        this.curriculumRepository = curriculumRepository;
        this.facultyRepository = facultyRepository;
        this.workloadRepository = workloadRepository;
        this.examRepository = examRepository;
        this.gradeRepository = gradeRepository;
        this.researchProjectRepository = researchProjectRepository;
        this.thesisRepository = thesisRepository;
        this.complianceRecordRepository = complianceRecordRepository;
        this.complianceAuditRepository = complianceAuditRepository;
        this.appUserRepository = appUserRepository;
        this.auditService = auditService;
    }

    @Transactional
    @CacheEvict(value = {"kpis", "complianceSummary"}, allEntries = true)
    public Student registerStudent(StudentRegistrationRequest request, String actorEmail) {
        Student student = new Student();
        student.setName(request.name());
        student.setDateOfBirth(request.dateOfBirth());
        student.setGender(request.gender());
        student.setAddress(request.address());
        student.setContactInfo(request.contactInfo());
        student.setEnrollmentDate(request.enrollmentDate());
        applyUniversity(student, request.universityId());

        Student saved = studentRepository.save(student);
        auditService.log(actorEmail, "REGISTER_STUDENT", "students/" + saved.getId());
        return saved;
    }

    @Transactional
    public StudentDocument addStudentDocument(StudentDocumentCreateRequest request, String actorEmail) {
        Student student = studentRepository.findById(request.studentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + request.studentId()));

        StudentDocument document = new StudentDocument();
        document.setStudent(student);
        document.setDocType(request.docType());
        document.setFileUri(request.fileUri());
        document.setUploadedDate(LocalDate.now());
        document.setVerificationStatus(VerificationStatus.PENDING);
        applyUniversity(document, request.universityId() == null ? student.getUniversityId() : request.universityId());

        StudentDocument saved = studentDocumentRepository.save(document);
        auditService.log(actorEmail, "UPLOAD_STUDENT_DOCUMENT", "student-documents/" + saved.getId());
        return saved;
    }

    @Transactional
    public StudentDocument verifyStudentDocument(UUID documentId, VerificationStatus status, String actorEmail) {
        StudentDocument document = studentDocumentRepository.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student document not found: " + documentId));
        document.setVerificationStatus(status);

        StudentDocument saved = studentDocumentRepository.save(document);
        auditService.log(actorEmail, "VERIFY_STUDENT_DOCUMENT", "student-documents/" + saved.getId());
        return saved;
    }

    @Transactional
    @CacheEvict(value = {"kpis", "complianceSummary"}, allEntries = true)
    public Course createCourse(CourseCreateRequest request, String actorEmail) {
        Course course = new Course();
        course.setTitle(request.title());
        course.setDepartmentId(request.departmentId());
        course.setCredits(request.credits());
        course.setDuration(request.duration());
        applyUniversity(course, request.universityId());

        Course saved = courseRepository.save(course);
        auditService.log(actorEmail, "CREATE_COURSE", "courses/" + saved.getId());
        return saved;
    }

    @Transactional
    public Curriculum createCurriculum(CurriculumCreateRequest request, String actorEmail) {
        Course course = courseRepository.findById(request.courseId())
            .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.courseId()));

        Curriculum curriculum = new Curriculum();
        curriculum.setCourse(course);
        curriculum.setDescription(request.description());
        curriculum.setModulesJson(request.modulesJson());
        applyUniversity(curriculum, request.universityId() == null ? course.getUniversityId() : request.universityId());

        Curriculum saved = curriculumRepository.save(curriculum);
        auditService.log(actorEmail, "CREATE_CURRICULUM", "curricula/" + saved.getId());
        return saved;
    }

    @Transactional
    public Faculty createFaculty(FacultyCreateRequest request, String actorEmail) {
        Faculty faculty = new Faculty();
        faculty.setName(request.name());
        faculty.setDepartmentId(request.departmentId());
        faculty.setPosition(request.position());
        faculty.setJoinDate(request.joinDate());
        applyUniversity(faculty, request.universityId());

        Faculty saved = facultyRepository.save(faculty);
        auditService.log(actorEmail, "CREATE_FACULTY", "faculties/" + saved.getId());
        return saved;
    }

    @Transactional
    public Workload assignWorkload(WorkloadAssignRequest request, String actorEmail) {
        Faculty faculty = facultyRepository.findById(request.facultyId())
            .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + request.facultyId()));
        Course course = courseRepository.findById(request.courseId())
            .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.courseId()));

        Workload workload = new Workload();
        workload.setFaculty(faculty);
        workload.setCourse(course);
        workload.setHours(request.hours());
        workload.setSemester(request.semester());
        applyUniversity(workload, request.universityId() == null ? faculty.getUniversityId() : request.universityId());

        Workload saved = workloadRepository.save(workload);
        auditService.log(actorEmail, "ASSIGN_WORKLOAD", "workloads/" + saved.getId());
        return saved;
    }

    @Transactional
    @CacheEvict(value = {"kpis", "complianceSummary"}, allEntries = true)
    public Exam scheduleExam(ExamScheduleRequest request, String actorEmail) {
        Course course = courseRepository.findById(request.courseId())
            .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.courseId()));

        Exam exam = new Exam();
        exam.setCourse(course);
        exam.setType(request.type());
        exam.setDate(request.date());
        applyUniversity(exam, request.universityId() == null ? course.getUniversityId() : request.universityId());

        Exam saved = examRepository.save(exam);
        auditService.log(actorEmail, "SCHEDULE_EXAM", "exams/" + saved.getId());
        return saved;
    }

    @Transactional
    @CacheEvict(value = {"kpis", "complianceSummary"}, allEntries = true)
    public Grade recordGrade(GradeRecordRequest request, String actorEmail) {
        Exam exam = examRepository.findById(request.examId())
            .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + request.examId()));
        Student student = studentRepository.findById(request.studentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + request.studentId()));

        Grade grade = new Grade();
        grade.setExam(exam);
        grade.setStudent(student);
        grade.setScore(request.score());
        grade.setGrade(request.grade());
        applyUniversity(grade, request.universityId() == null ? exam.getUniversityId() : request.universityId());

        Grade saved = gradeRepository.save(grade);
        auditService.log(actorEmail, "RECORD_GRADE", "grades/" + saved.getId());
        return saved;
    }

    @Transactional
    @CacheEvict(value = {"kpis", "complianceSummary"}, allEntries = true)
    public ResearchProject createResearchProject(ResearchProjectCreateRequest request, String actorEmail) {
        Faculty faculty = facultyRepository.findById(request.facultyId())
            .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + request.facultyId()));
        Student student = studentRepository.findById(request.studentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + request.studentId()));

        ResearchProject project = new ResearchProject();
        project.setTitle(request.title());
        project.setFaculty(faculty);
        project.setStudent(student);
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
        applyUniversity(project, request.universityId() == null ? faculty.getUniversityId() : request.universityId());

        ResearchProject saved = researchProjectRepository.save(project);
        auditService.log(actorEmail, "CREATE_RESEARCH_PROJECT", "research-projects/" + saved.getId());
        return saved;
    }

    @Transactional
    @CacheEvict(value = {"kpis", "complianceSummary"}, allEntries = true)
    public Thesis submitThesis(ThesisSubmitRequest request, String actorEmail) {
        Student student = studentRepository.findById(request.studentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + request.studentId()));
        Faculty supervisor = facultyRepository.findById(request.supervisorId())
            .orElseThrow(() -> new ResourceNotFoundException("Supervisor not found: " + request.supervisorId()));

        Thesis thesis = new Thesis();
        thesis.setStudent(student);
        thesis.setTitle(request.title());
        thesis.setSupervisor(supervisor);
        thesis.setSubmissionDate(request.submissionDate() == null ? LocalDate.now() : request.submissionDate());
        applyUniversity(thesis, request.universityId() == null ? student.getUniversityId() : request.universityId());

        Thesis saved = thesisRepository.save(thesis);
        auditService.log(actorEmail, "SUBMIT_THESIS", "theses/" + saved.getId());
        return saved;
    }

    @Transactional
    @CacheEvict(value = {"kpis", "complianceSummary"}, allEntries = true)
    public ComplianceRecord createComplianceRecord(ComplianceRecordCreateRequest request, String actorEmail) {
        ComplianceRecord record = new ComplianceRecord();
        record.setEntityId(request.entityId());
        record.setType(request.type());
        record.setResult(request.result());
        record.setDate(request.date());
        record.setNotes(request.notes());
        applyUniversity(record, request.universityId());

        ComplianceRecord saved = complianceRecordRepository.save(record);
        auditService.log(actorEmail, "CREATE_COMPLIANCE_RECORD", "compliance-records/" + saved.getId());
        return saved;
    }

    @Transactional
    @CacheEvict(value = {"kpis", "complianceSummary"}, allEntries = true)
    public ComplianceAudit createComplianceAudit(ComplianceAuditCreateRequest request, String actorEmail) {
        AppUser officer = appUserRepository.findById(request.officerId())
            .orElseThrow(() -> new ResourceNotFoundException("Officer not found: " + request.officerId()));

        ComplianceAudit audit = new ComplianceAudit();
        audit.setOfficer(officer);
        audit.setScope(request.scope());
        audit.setFindings(request.findings());
        audit.setDate(request.date());
        applyUniversity(audit, request.universityId() == null ? officer.getUniversityId() : request.universityId());

        ComplianceAudit saved = complianceAuditRepository.save(audit);
        auditService.log(actorEmail, "CREATE_COMPLIANCE_AUDIT", "compliance-audits/" + saved.getId());
        return saved;
    }

    private void applyUniversity(BaseEntity entity, String universityId) {
        if (universityId != null && !universityId.isBlank()) {
            entity.setUniversityId(universityId);
        }
    }
}

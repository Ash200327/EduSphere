package com.example.EduSphere.api.v1.workflow;

import com.example.EduSphere.domain.enums.VerificationStatus;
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
import com.example.EduSphere.repository.GradeRepository;
import com.example.EduSphere.service.AcademicWorkflowService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workflow")
public class AcademicWorkflowController {

    private final AcademicWorkflowService academicWorkflowService;
    private final GradeRepository gradeRepository;

    public AcademicWorkflowController(AcademicWorkflowService academicWorkflowService, GradeRepository gradeRepository) {
        this.academicWorkflowService = academicWorkflowService;
        this.gradeRepository = gradeRepository;
    }

    @PostMapping("/students")
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD')")
    public ResponseEntity<Student> registerStudent(
        @Valid @RequestBody StudentRegistrationRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.registerStudent(request, authentication.getName()));
    }

    @PostMapping("/students/documents")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN','DEPARTMENT_HEAD')")
    public ResponseEntity<StudentDocument> uploadDocument(
        @Valid @RequestBody StudentDocumentCreateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.addStudentDocument(request, authentication.getName()));
    }

    @PatchMapping("/students/documents/{documentId}/verify")
    @PreAuthorize("hasAnyRole('ADMIN','COMPLIANCE_OFFICER','DEPARTMENT_HEAD')")
    public ResponseEntity<StudentDocument> verifyDocument(
        @PathVariable UUID documentId,
        @Valid @RequestBody StudentDocumentVerificationRequest request,
        Authentication authentication
    ) {
        VerificationStatus status = request.verificationStatus();
        return ResponseEntity.ok(academicWorkflowService.verifyStudentDocument(documentId, status, authentication.getName()));
    }

    @PostMapping("/courses")
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD','FACULTY')")
    public ResponseEntity<Course> createCourse(
        @Valid @RequestBody CourseCreateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.createCourse(request, authentication.getName()));
    }

    @PostMapping("/curricula")
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD','FACULTY')")
    public ResponseEntity<Curriculum> createCurriculum(
        @Valid @RequestBody CurriculumCreateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.createCurriculum(request, authentication.getName()));
    }

    @PostMapping("/faculties")
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD')")
    public ResponseEntity<Faculty> createFaculty(
        @Valid @RequestBody FacultyCreateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.createFaculty(request, authentication.getName()));
    }

    @PostMapping("/workloads")
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD')")
    public ResponseEntity<Workload> assignWorkload(
        @Valid @RequestBody WorkloadAssignRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.assignWorkload(request, authentication.getName()));
    }

    @PostMapping("/exams")
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD','FACULTY')")
    public ResponseEntity<Exam> scheduleExam(
        @Valid @RequestBody ExamScheduleRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.scheduleExam(request, authentication.getName()));
    }

    @PostMapping("/grades")
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD','FACULTY')")
    public ResponseEntity<Grade> recordGrade(
        @Valid @RequestBody GradeRecordRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.recordGrade(request, authentication.getName()));
    }

    @GetMapping("/grades/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD','FACULTY','STUDENT')")
    public ResponseEntity<List<Grade>> getStudentGrades(@PathVariable UUID studentId) {
        return ResponseEntity.ok(gradeRepository.findByStudentId(studentId));
    }

    @PostMapping("/research-projects")
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD','FACULTY')")
    public ResponseEntity<ResearchProject> createResearchProject(
        @Valid @RequestBody ResearchProjectCreateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.createResearchProject(request, authentication.getName()));
    }

    @PostMapping("/theses")
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD','FACULTY','STUDENT')")
    public ResponseEntity<Thesis> submitThesis(
        @Valid @RequestBody ThesisSubmitRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.submitThesis(request, authentication.getName()));
    }

    @PostMapping("/compliance-records")
    @PreAuthorize("hasAnyRole('ADMIN','COMPLIANCE_OFFICER','REGULATOR')")
    public ResponseEntity<ComplianceRecord> createComplianceRecord(
        @Valid @RequestBody ComplianceRecordCreateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.createComplianceRecord(request, authentication.getName()));
    }

    @PostMapping("/compliance-audits")
    @PreAuthorize("hasAnyRole('ADMIN','COMPLIANCE_OFFICER','REGULATOR')")
    public ResponseEntity<ComplianceAudit> createComplianceAudit(
        @Valid @RequestBody ComplianceAuditCreateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(academicWorkflowService.createComplianceAudit(request, authentication.getName()));
    }
}

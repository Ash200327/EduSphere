package com.example.EduSphere.service;

import com.example.EduSphere.common.exception.BadRequestException;
import com.example.EduSphere.common.exception.ResourceNotFoundException;
import com.example.EduSphere.domain.model.Enrollment;
import com.example.EduSphere.repository.CourseRepository;
import com.example.EduSphere.repository.EnrollmentRepository;
import com.example.EduSphere.repository.StudentRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final AuditService auditService;

    public EnrollmentService(
        EnrollmentRepository enrollmentRepository,
        StudentRepository studentRepository,
        CourseRepository courseRepository,
        AuditService auditService
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.auditService = auditService;
    }

    @Transactional
    public Enrollment enroll(UUID studentId, UUID courseId, String semester, String actorEmail) {
        if (enrollmentRepository.existsByStudentIdAndCourseIdAndSemester(studentId, courseId, semester)) {
            throw new BadRequestException("Student is already enrolled in this course for semester " + semester);
        }

        var student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        var course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + courseId));

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setSemester(semester);
        enrollment.setEnrolledDate(LocalDate.now());

        Enrollment saved = enrollmentRepository.save(enrollment);
        auditService.log(actorEmail, "ENROLL_STUDENT", "enrollments/" + saved.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getByStudent(UUID studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getByCourse(UUID courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }
}

package com.example.EduSphere.api.v1;

import com.example.EduSphere.common.exception.BadRequestException;
import com.example.EduSphere.domain.model.Enrollment;
import com.example.EduSphere.service.EnrollmentService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public ResponseEntity<Enrollment> enroll(@Valid @RequestBody EnrollmentRequest request, Authentication authentication) {
        String actorEmail = authentication == null ? "system" : authentication.getName();
        Enrollment enrollment = enrollmentService.enroll(request.studentId(), request.courseId(), request.semester(), actorEmail);
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollment);
    }

    @GetMapping
    public ResponseEntity<List<Enrollment>> getEnrollments(
        @RequestParam(required = false) UUID studentId,
        @RequestParam(required = false) UUID courseId
    ) {
        if (studentId != null) {
            return ResponseEntity.ok(enrollmentService.getByStudent(studentId));
        }
        if (courseId != null) {
            return ResponseEntity.ok(enrollmentService.getByCourse(courseId));
        }
        throw new BadRequestException("Provide either studentId or courseId query parameter");
    }
}

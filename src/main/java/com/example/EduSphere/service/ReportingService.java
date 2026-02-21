package com.example.EduSphere.service;

import com.example.EduSphere.domain.enums.EntityStatus;
import com.example.EduSphere.repository.ComplianceRecordRepository;
import com.example.EduSphere.repository.CourseRepository;
import com.example.EduSphere.repository.ExamRepository;
import com.example.EduSphere.repository.GradeRepository;
import com.example.EduSphere.repository.ResearchProjectRepository;
import com.example.EduSphere.repository.StudentRepository;
import com.example.EduSphere.repository.ThesisRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportingService {

    private static final double PASS_SCORE = 50.0;

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final GradeRepository gradeRepository;
    private final ComplianceRecordRepository complianceRecordRepository;
    private final ResearchProjectRepository researchProjectRepository;
    private final ThesisRepository thesisRepository;

    public ReportingService(
        StudentRepository studentRepository,
        CourseRepository courseRepository,
        ExamRepository examRepository,
        GradeRepository gradeRepository,
        ComplianceRecordRepository complianceRecordRepository,
        ResearchProjectRepository researchProjectRepository,
        ThesisRepository thesisRepository
    ) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.examRepository = examRepository;
        this.gradeRepository = gradeRepository;
        this.complianceRecordRepository = complianceRecordRepository;
        this.researchProjectRepository = researchProjectRepository;
        this.thesisRepository = thesisRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> kpis() {
        return kpis(null);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "kpis", key = "#universityId == null ? 'GLOBAL' : #universityId")
    public Map<String, Object> kpis(String universityId) {
        boolean scoped = universityId != null && !universityId.isBlank();

        long totalGrades = scoped ? gradeRepository.countByUniversityId(universityId) : gradeRepository.count();
        long passedGrades = scoped
            ? gradeRepository.countByScoreGreaterThanEqualAndUniversityId(PASS_SCORE, universityId)
            : gradeRepository.countByScoreGreaterThanEqual(PASS_SCORE);

        long totalCompliance = scoped
            ? complianceRecordRepository.countByUniversityId(universityId)
            : complianceRecordRepository.count();
        long compliantRecords = scoped
            ? complianceRecordRepository.countByResultIgnoreCaseAndUniversityId("COMPLIANT", universityId)
                + complianceRecordRepository.countByResultIgnoreCaseAndUniversityId("PASS", universityId)
            : complianceRecordRepository.countByResultIgnoreCase("COMPLIANT")
                + complianceRecordRepository.countByResultIgnoreCase("PASS");

        long totalThesis = scoped ? thesisRepository.countByUniversityId(universityId) : thesisRepository.count();
        long completedThesis = scoped
            ? thesisRepository.countByStatusAndUniversityId(EntityStatus.COMPLETED, universityId)
            : thesisRepository.countByStatus(EntityStatus.COMPLETED);

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("scope", scoped ? universityId : "GLOBAL");
        metrics.put("students", scoped ? studentRepository.countByUniversityId(universityId) : studentRepository.count());
        metrics.put("courses", scoped ? courseRepository.countByUniversityId(universityId) : courseRepository.count());
        metrics.put("exams", scoped ? examRepository.countByUniversityId(universityId) : examRepository.count());
        metrics.put(
            "activeResearchProjects",
            scoped
                ? researchProjectRepository.countByStatusAndUniversityId(EntityStatus.ACTIVE, universityId)
                : researchProjectRepository.countByStatus(EntityStatus.ACTIVE)
        );
        metrics.put("examPassPercentage", percentage(passedGrades, totalGrades));
        metrics.put("complianceAdherencePercentage", percentage(compliantRecords, totalCompliance));
        metrics.put("graduationRatePercentage", percentage(completedThesis, totalThesis));
        return metrics;
    }

    private double percentage(long success, long total) {
        if (total == 0) {
            return 0.0;
        }
        return BigDecimal.valueOf((success * 100.0) / total)
            .setScale(2, RoundingMode.HALF_UP)
            .doubleValue();
    }
}

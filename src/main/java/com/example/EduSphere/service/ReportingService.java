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
        long totalGrades = gradeRepository.count();
        long passedGrades = gradeRepository.countByScoreGreaterThanEqual(PASS_SCORE);

        long totalCompliance = complianceRecordRepository.count();
        long compliantRecords = complianceRecordRepository.countByResultIgnoreCase("COMPLIANT")
            + complianceRecordRepository.countByResultIgnoreCase("PASS");

        long totalThesis = thesisRepository.count();
        long completedThesis = thesisRepository.countByStatus(EntityStatus.COMPLETED);

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("students", studentRepository.count());
        metrics.put("courses", courseRepository.count());
        metrics.put("exams", examRepository.count());
        metrics.put("activeResearchProjects", researchProjectRepository.countByStatus(EntityStatus.ACTIVE));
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

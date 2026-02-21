package com.example.EduSphere.service;

import com.example.EduSphere.repository.ComplianceAuditRepository;
import com.example.EduSphere.repository.ComplianceRecordRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComplianceService {

    private final ComplianceRecordRepository complianceRecordRepository;
    private final ComplianceAuditRepository complianceAuditRepository;

    public ComplianceService(
        ComplianceRecordRepository complianceRecordRepository,
        ComplianceAuditRepository complianceAuditRepository
    ) {
        this.complianceRecordRepository = complianceRecordRepository;
        this.complianceAuditRepository = complianceAuditRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> summary() {
        return summary(null);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "complianceSummary", key = "#universityId == null ? 'GLOBAL' : #universityId")
    public Map<String, Object> summary(String universityId) {
        boolean scoped = universityId != null && !universityId.isBlank();
        long total = scoped ? complianceRecordRepository.countByUniversityId(universityId) : complianceRecordRepository.count();
        long compliant = scoped
            ? complianceRecordRepository.countByResultIgnoreCaseAndUniversityId("COMPLIANT", universityId)
                + complianceRecordRepository.countByResultIgnoreCaseAndUniversityId("PASS", universityId)
            : complianceRecordRepository.countByResultIgnoreCase("COMPLIANT")
                + complianceRecordRepository.countByResultIgnoreCase("PASS");

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("scope", scoped ? universityId : "GLOBAL");
        summary.put("totalRecords", total);
        summary.put("compliantRecords", compliant);
        summary.put("nonCompliantRecords", Math.max(0, total - compliant));
        summary.put(
            "recentAudits",
            scoped
                ? complianceAuditRepository.findTop10ByUniversityIdOrderByCreatedAtDesc(universityId)
                : complianceAuditRepository.findTop10ByOrderByCreatedAtDesc()
        );
        return summary;
    }
}

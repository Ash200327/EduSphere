package com.example.EduSphere.service;

import com.example.EduSphere.repository.ComplianceAuditRepository;
import com.example.EduSphere.repository.ComplianceRecordRepository;
import java.util.LinkedHashMap;
import java.util.Map;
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
        long total = complianceRecordRepository.count();
        long compliant = complianceRecordRepository.countByResultIgnoreCase("COMPLIANT")
            + complianceRecordRepository.countByResultIgnoreCase("PASS");

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalRecords", total);
        summary.put("compliantRecords", compliant);
        summary.put("nonCompliantRecords", Math.max(0, total - compliant));
        summary.put("recentAudits", complianceAuditRepository.findTop10ByOrderByCreatedAtDesc());
        return summary;
    }
}

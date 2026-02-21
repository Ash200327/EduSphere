package com.example.EduSphere.api.v1.admin;

import com.example.EduSphere.domain.model.AuditLog;
import com.example.EduSphere.repository.AuditLogRepository;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/audits")
@PreAuthorize("hasAnyRole('ADMIN','COMPLIANCE_OFFICER','REGULATOR')")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    public AuditLogController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping
    public ResponseEntity<List<AuditLog>> recent(@RequestParam(defaultValue = "UNIV-001") String universityId) {
        return ResponseEntity.ok(auditLogRepository.findTop100ByUniversityIdOrderByCreatedAtDesc(universityId));
    }
}

package com.example.EduSphere.repository;

import com.example.EduSphere.domain.model.ComplianceAudit;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource
public interface ComplianceAuditRepository extends JpaRepository<ComplianceAudit, UUID> {

    List<ComplianceAudit> findTop10ByOrderByCreatedAtDesc();

    List<ComplianceAudit> findTop10ByUniversityIdOrderByCreatedAtDesc(String universityId);
}

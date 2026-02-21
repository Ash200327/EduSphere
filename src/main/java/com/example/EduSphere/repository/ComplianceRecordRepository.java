package com.example.EduSphere.repository;

import com.example.EduSphere.domain.model.ComplianceRecord;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource
public interface ComplianceRecordRepository extends JpaRepository<ComplianceRecord, UUID> {

    long countByResultIgnoreCase(String result);

    long countByUniversityId(String universityId);

    long countByResultIgnoreCaseAndUniversityId(String result, String universityId);
}

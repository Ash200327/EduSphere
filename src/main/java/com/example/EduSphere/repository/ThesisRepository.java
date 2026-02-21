package com.example.EduSphere.repository;

import com.example.EduSphere.domain.model.Thesis;
import com.example.EduSphere.domain.enums.EntityStatus;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource
public interface ThesisRepository extends JpaRepository<Thesis, UUID> {

    long countByStatus(EntityStatus status);

    long countByUniversityId(String universityId);

    long countByStatusAndUniversityId(EntityStatus status, String universityId);
}

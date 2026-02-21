package com.example.EduSphere.repository;

import com.example.EduSphere.domain.model.ResearchProject;
import com.example.EduSphere.domain.enums.EntityStatus;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource
public interface ResearchProjectRepository extends JpaRepository<ResearchProject, UUID> {

    long countByStatus(EntityStatus status);

    long countByStatusAndUniversityId(EntityStatus status, String universityId);
}

package com.example.EduSphere.repository;

import com.example.EduSphere.domain.model.Grade;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource
public interface GradeRepository extends JpaRepository<Grade, UUID> {

    long countByScoreGreaterThanEqual(Double passScore);

    long countByScoreLessThan(Double passScore);

    long countByScoreGreaterThanEqualAndUniversityId(Double passScore, String universityId);

    List<Grade> findByStudentId(UUID studentId);

    long countByUniversityId(String universityId);
}

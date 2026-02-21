package com.example.EduSphere.repository;

import com.example.EduSphere.domain.model.Course;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource
public interface CourseRepository extends JpaRepository<Course, UUID> {

    long countByUniversityId(String universityId);
}

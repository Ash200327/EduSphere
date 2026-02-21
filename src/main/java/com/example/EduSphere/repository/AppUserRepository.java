package com.example.EduSphere.repository;

import com.example.EduSphere.domain.model.AppUser;
import com.example.EduSphere.domain.enums.UserRole;
import java.util.List;
import java.util.UUID;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(exported = false)
public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByEmailIgnoreCase(String email);

    List<AppUser> findByUniversityId(String universityId);

    long countByRoleAndUniversityId(UserRole role, String universityId);
}

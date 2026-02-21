package com.example.EduSphere.service;

import com.example.EduSphere.api.v1.admin.AdminCreateUserRequest;
import com.example.EduSphere.api.v1.admin.AdminUpdateUserRequest;
import com.example.EduSphere.api.v1.admin.UserSummary;
import com.example.EduSphere.common.exception.BadRequestException;
import com.example.EduSphere.common.exception.ResourceNotFoundException;
import com.example.EduSphere.domain.model.AppUser;
import com.example.EduSphere.repository.AppUserRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserManagementService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserManagementService(
        AppUserRepository appUserRepository,
        PasswordEncoder passwordEncoder,
        AuditService auditService
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Transactional
    public UserSummary create(AdminCreateUserRequest request, String actorEmail) {
        appUserRepository.findByEmailIgnoreCase(request.email()).ifPresent(existing -> {
            throw new BadRequestException("Email is already registered");
        });

        AppUser user = new AppUser();
        user.setName(request.name());
        user.setEmail(request.email().toLowerCase());
        user.setPhone(request.phone());
        user.setRole(request.role());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        if (request.universityId() != null && !request.universityId().isBlank()) {
            user.setUniversityId(request.universityId());
        }

        AppUser saved = appUserRepository.save(user);
        auditService.log(actorEmail, "ADMIN_CREATE_USER", "admin/users/" + saved.getId());
        return toSummary(saved);
    }

    @Transactional(readOnly = true)
    public Page<UserSummary> list(Pageable pageable, String universityId) {
        Page<AppUser> page;
        if (universityId == null || universityId.isBlank()) {
            page = appUserRepository.findAll(pageable);
        } else {
            List<AppUser> users = appUserRepository.findByUniversityId(universityId);
            page = new org.springframework.data.domain.PageImpl<>(users, pageable, users.size());
        }
        return page.map(this::toSummary);
    }

    @Transactional
    public UserSummary update(UUID userId, AdminUpdateUserRequest request, String actorEmail) {
        AppUser user = appUserRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        user.setRole(request.role());
        user.setStatus(request.status());

        AppUser saved = appUserRepository.save(user);
        auditService.log(actorEmail, "ADMIN_UPDATE_USER", "admin/users/" + saved.getId());
        return toSummary(saved);
    }

    private UserSummary toSummary(AppUser user) {
        return new UserSummary(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPhone(),
            user.getRole(),
            user.getStatus(),
            user.getUniversityId()
        );
    }
}

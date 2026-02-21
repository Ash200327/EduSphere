package com.example.EduSphere.api.v1.admin;

import com.example.EduSphere.domain.enums.EntityStatus;
import com.example.EduSphere.domain.enums.UserRole;
import java.util.UUID;

public record UserSummary(
    UUID id,
    String name,
    String email,
    String phone,
    UserRole role,
    EntityStatus status,
    String universityId
) {
}

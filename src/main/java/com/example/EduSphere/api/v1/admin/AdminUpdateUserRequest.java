package com.example.EduSphere.api.v1.admin;

import com.example.EduSphere.domain.enums.EntityStatus;
import com.example.EduSphere.domain.enums.UserRole;
import jakarta.validation.constraints.NotNull;

public record AdminUpdateUserRequest(
    @NotNull UserRole role,
    @NotNull EntityStatus status
) {
}

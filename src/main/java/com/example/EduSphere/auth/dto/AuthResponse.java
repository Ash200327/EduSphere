package com.example.EduSphere.auth.dto;

import com.example.EduSphere.domain.enums.UserRole;
import java.util.UUID;

public record AuthResponse(
    String token,
    UUID userId,
    String name,
    UserRole role
) {
}

package com.example.EduSphere.auth.dto;

import com.example.EduSphere.domain.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank String name,
    @Email @NotBlank String email,
    @NotBlank String phone,
    @NotBlank @Size(min = 8, max = 100) String password,
    UserRole role,
    String universityId
) {
}

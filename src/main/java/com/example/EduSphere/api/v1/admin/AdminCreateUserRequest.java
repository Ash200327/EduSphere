package com.example.EduSphere.api.v1.admin;

import com.example.EduSphere.domain.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdminCreateUserRequest(
    @NotBlank String name,
    @Email @NotBlank String email,
    @NotBlank String phone,
    @NotBlank @Size(min = 8, max = 100) String password,
    @NotNull UserRole role,
    String universityId
) {
}

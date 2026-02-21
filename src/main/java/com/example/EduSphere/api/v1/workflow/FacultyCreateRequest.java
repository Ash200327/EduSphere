package com.example.EduSphere.api.v1.workflow;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record FacultyCreateRequest(
    @NotBlank String name,
    @NotBlank String departmentId,
    String position,
    LocalDate joinDate,
    String universityId
) {
}

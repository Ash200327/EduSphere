package com.example.EduSphere.api.v1.workflow;

import jakarta.validation.constraints.NotBlank;

public record CourseCreateRequest(
    @NotBlank String title,
    @NotBlank String departmentId,
    Integer credits,
    String duration,
    String universityId
) {
}

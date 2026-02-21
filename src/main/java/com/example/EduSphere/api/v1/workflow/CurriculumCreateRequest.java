package com.example.EduSphere.api.v1.workflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CurriculumCreateRequest(
    @NotNull UUID courseId,
    @NotBlank String description,
    @NotBlank String modulesJson,
    String universityId
) {
}

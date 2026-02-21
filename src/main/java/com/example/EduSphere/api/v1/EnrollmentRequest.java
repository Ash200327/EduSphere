package com.example.EduSphere.api.v1;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record EnrollmentRequest(
    @NotNull UUID studentId,
    @NotNull UUID courseId,
    @NotBlank String semester
) {
}

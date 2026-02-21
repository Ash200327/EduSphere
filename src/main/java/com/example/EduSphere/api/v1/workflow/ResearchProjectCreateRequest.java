package com.example.EduSphere.api.v1.workflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record ResearchProjectCreateRequest(
    @NotBlank String title,
    @NotNull UUID facultyId,
    @NotNull UUID studentId,
    LocalDate startDate,
    LocalDate endDate,
    String universityId
) {
}

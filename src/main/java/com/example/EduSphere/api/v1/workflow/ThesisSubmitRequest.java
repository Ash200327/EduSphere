package com.example.EduSphere.api.v1.workflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record ThesisSubmitRequest(
    @NotNull UUID studentId,
    @NotBlank String title,
    @NotNull UUID supervisorId,
    LocalDate submissionDate,
    String universityId
) {
}

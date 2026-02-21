package com.example.EduSphere.api.v1.workflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record ComplianceAuditCreateRequest(
    @NotNull UUID officerId,
    @NotBlank String scope,
    String findings,
    LocalDate date,
    String universityId
) {
}

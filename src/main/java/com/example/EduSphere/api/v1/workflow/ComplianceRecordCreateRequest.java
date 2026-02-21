package com.example.EduSphere.api.v1.workflow;

import com.example.EduSphere.domain.enums.ComplianceEntityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ComplianceRecordCreateRequest(
    @NotBlank String entityId,
    @NotNull ComplianceEntityType type,
    @NotBlank String result,
    LocalDate date,
    String notes,
    String universityId
) {
}

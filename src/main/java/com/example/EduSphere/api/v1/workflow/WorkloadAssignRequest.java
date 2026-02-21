package com.example.EduSphere.api.v1.workflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record WorkloadAssignRequest(
    @NotNull UUID facultyId,
    @NotNull UUID courseId,
    Integer hours,
    @NotBlank String semester,
    String universityId
) {
}

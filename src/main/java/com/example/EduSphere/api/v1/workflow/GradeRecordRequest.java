package com.example.EduSphere.api.v1.workflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record GradeRecordRequest(
    @NotNull UUID examId,
    @NotNull UUID studentId,
    @NotNull Double score,
    @NotBlank String grade,
    String universityId
) {
}

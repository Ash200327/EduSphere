package com.example.EduSphere.api.v1.workflow;

import com.example.EduSphere.domain.enums.ExamType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record ExamScheduleRequest(
    @NotNull UUID courseId,
    @NotNull ExamType type,
    @NotNull LocalDate date,
    String universityId
) {
}

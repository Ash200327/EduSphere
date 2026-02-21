package com.example.EduSphere.api.v1.workflow;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record StudentRegistrationRequest(
    @NotBlank String name,
    LocalDate dateOfBirth,
    String gender,
    String address,
    @NotBlank String contactInfo,
    LocalDate enrollmentDate,
    String universityId
) {
}

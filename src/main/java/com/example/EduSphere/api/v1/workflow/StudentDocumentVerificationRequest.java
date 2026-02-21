package com.example.EduSphere.api.v1.workflow;

import com.example.EduSphere.domain.enums.VerificationStatus;
import jakarta.validation.constraints.NotNull;

public record StudentDocumentVerificationRequest(
    @NotNull VerificationStatus verificationStatus
) {
}

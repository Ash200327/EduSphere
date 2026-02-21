package com.example.EduSphere.api.v1.workflow;

import com.example.EduSphere.domain.enums.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record StudentDocumentCreateRequest(
    @NotNull UUID studentId,
    @NotNull DocumentType docType,
    @NotBlank String fileUri,
    String universityId
) {
}

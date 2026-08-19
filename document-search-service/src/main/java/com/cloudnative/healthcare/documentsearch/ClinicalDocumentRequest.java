package com.cloudnative.healthcare.documentsearch;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record ClinicalDocumentRequest(UUID patientId, @NotBlank String title, @NotBlank String content) {
}

package com.cloudnative.healthcare.documentsearch;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

@Entity
public class ClinicalDocument {
    @Id
    @GeneratedValue
    private UUID id;

    private UUID patientId;

    @NotBlank
    private String title;

    @NotBlank
    private String content;

    protected ClinicalDocument() {
    }

    public ClinicalDocument(UUID patientId, String title, String content) {
        this.patientId = patientId;
        this.title = title;
        this.content = content;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }
}

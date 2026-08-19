package com.cloudnative.healthcare.documentsearch;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClinicalDocumentService {
    private final ClinicalDocumentRepository documentRepository;
    private final DocumentEmbeddingIndex embeddingIndex;

    public ClinicalDocumentService(ClinicalDocumentRepository documentRepository, DocumentEmbeddingIndex embeddingIndex) {
        this.documentRepository = documentRepository;
        this.embeddingIndex = embeddingIndex;
    }

    public ClinicalDocument save(ClinicalDocumentRequest request) {
        ClinicalDocument document = documentRepository.save(
                new ClinicalDocument(request.patientId(), request.title(), request.content()));
        embeddingIndex.index(document);
        return document;
    }

    public List<ClinicalDocument> search(String query) {
        if (query == null || query.isBlank()) {
            return documentRepository.findAll();
        }
        return embeddingIndex.search(query);
    }
}

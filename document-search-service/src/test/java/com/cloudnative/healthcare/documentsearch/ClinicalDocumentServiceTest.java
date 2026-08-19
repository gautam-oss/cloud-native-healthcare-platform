package com.cloudnative.healthcare.documentsearch;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClinicalDocumentServiceTest {
    @Mock
    private ClinicalDocumentRepository documentRepository;

    @Mock
    private DocumentEmbeddingIndex embeddingIndex;

    @InjectMocks
    private ClinicalDocumentService documentService;

    @Test
    void searchesTitlesAndContent() {
        UUID patientId = UUID.randomUUID();
        ClinicalDocument document = new ClinicalDocument(patientId, "Discharge summary", "Patient recovering well");
        when(embeddingIndex.search("recovering"))
                .thenReturn(List.of(document));

        List<ClinicalDocument> results = documentService.search("recovering");

        assertEquals(List.of(document), results);
    }
}

package com.cloudnative.healthcare.documentsearch;

import java.util.List;

public interface DocumentEmbeddingIndex {
    void rebuild(List<ClinicalDocument> documents);

    void index(ClinicalDocument document);

    List<ClinicalDocument> search(String query);
}

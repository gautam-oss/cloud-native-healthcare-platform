package com.cloudnative.healthcare.documentsearch;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LangChainDocumentEmbeddingIndex implements DocumentEmbeddingIndex {
    private final ClinicalDocumentRepository documentRepository;
    private final EmbeddingModel embeddingModel;
    private final Map<UUID, ClinicalDocument> documents = new ConcurrentHashMap<>();
    private volatile InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

    public LangChainDocumentEmbeddingIndex(ClinicalDocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
        this.embeddingModel = new AllMiniLmL6V2EmbeddingModel();
    }

    @PostConstruct
    public void loadExistingDocuments() {
        rebuild(documentRepository.findAll());
    }

    @Override
    public synchronized void rebuild(List<ClinicalDocument> clinicalDocuments) {
        InMemoryEmbeddingStore<TextSegment> rebuiltStore = new InMemoryEmbeddingStore<>();
        documents.clear();
        for (ClinicalDocument document : clinicalDocuments) {
            addToStore(rebuiltStore, document);
        }
        embeddingStore = rebuiltStore;
    }

    @Override
    public synchronized void index(ClinicalDocument document) {
        documents.put(document.getId(), document);
        embeddingStore.add(embeddingModel.embed(toText(document)).content(), TextSegment.from(document.getId().toString()));
    }

    @Override
    public List<ClinicalDocument> search(String query) {
        Embedding queryEmbedding = embeddingModel.embed(query).content();
        return embeddingStore.search(EmbeddingSearchRequest.builder()
                        .queryEmbedding(queryEmbedding)
                        .maxResults(10)
                        .minScore(0.35)
                        .build())
                .matches()
                .stream()
                .map(match -> documents.get(UUID.fromString(match.embedded().text())))
                .filter(document -> document != null)
                .toList();
    }

    private void addToStore(InMemoryEmbeddingStore<TextSegment> store, ClinicalDocument document) {
        documents.put(document.getId(), document);
        store.add(embeddingModel.embed(toText(document)).content(), TextSegment.from(document.getId().toString()));
    }

    private String toText(ClinicalDocument document) {
        return document.getTitle() + "\n" + document.getContent();
    }
}

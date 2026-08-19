package com.cloudnative.healthcare.documentsearch;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class ClinicalDocumentController {
    private final ClinicalDocumentService documentService;

    public ClinicalDocumentController(ClinicalDocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClinicalDocument save(@Valid @RequestBody ClinicalDocumentRequest request) {
        return documentService.save(request);
    }

    @GetMapping("/search")
    public List<ClinicalDocument> search(@RequestParam(required = false) String q) {
        return documentService.search(q);
    }
}

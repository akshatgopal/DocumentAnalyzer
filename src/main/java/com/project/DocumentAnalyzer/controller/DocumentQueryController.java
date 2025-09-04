package com.project.DocumentAnalyzer.controller;


import com.project.DocumentAnalyzer.service.DocumentQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/qa")
public class DocumentQueryController {
    private final DocumentQueryService queryService;

    public DocumentQueryController(DocumentQueryService queryService){
        this.queryService = queryService;
    }

    /**
     * Handles user questions and returns a generated answer based on the knowledge base.
     *
     * @param query The user's question.
     * @return The generated answer from the RAG system.
     */
    @GetMapping("/query")
    public String queryDocuments(@RequestParam("query") String query) {
        return queryService.getAnswer(query);
    }
}

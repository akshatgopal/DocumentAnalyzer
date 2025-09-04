package com.project.DocumentAnalyzer.service;


import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;

    public DocumentIngestionService(VectorStore vectorStore){
        this.vectorStore = vectorStore;
    }

    /**
     * Processes an uploaded file by parsing, chunking, and storing its content
     * and embeddings in the vector store.
     *
     * @param file The multipart file to be processed.
     * @throws IOException if an I/O error occurs during file processing.
     */

    public void processAndStore(MultipartFile file) throws IOException {
        try(InputStream inputStream = file.getInputStream()) {
            // Step 1: Parse the Document
            // This reader extracts content from each page of a PDF.
            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(new InputStreamResource((inputStream)));

            List<Document> documents = pdfReader.get();
            documents.forEach(document -> {
                document.getMetadata().put("source", file.getOriginalFilename());
            });

            TokenTextSplitter textSplitter = new TokenTextSplitter();
            List<Document> chunks = textSplitter.apply(pdfReader.get());

            vectorStore.add(chunks);
        }
    }


}

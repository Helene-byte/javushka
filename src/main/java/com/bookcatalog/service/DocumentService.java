package com.bookcatalog.service;

import com.bookcatalog.dto.CreateDocumentRequest;
import com.bookcatalog.dto.DocumentResponse;
import com.bookcatalog.dto.PagedResponse;
import com.bookcatalog.exception.DocumentNotFoundException;
import com.bookcatalog.model.Document;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DocumentService {
    private final List<Document> documents = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    private final Path uploadDir  = Path.of("uploads");

    public DocumentService() {
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize upload folder", e);
        }
    }

    public DocumentResponse createDocument(CreateDocumentRequest request) {
        Document doc = new Document(
                idCounter.getAndIncrement(),
                request.getTitle(),
                request.getDescription(),
                request.getAuthor(),
                request.getCategory().toLowerCase(),
                LocalDateTime.now(),
                null
        );
        documents.add(doc);
        return mapToResponse(doc);
    }

    public DocumentResponse getDocumentById(Long id) {
       Document doc = findDocumentEntity(id);
       return mapToResponse(doc);
    }

    public Document findDocumentEntity(Long id) {
        return documents.stream()
                .filter(doc -> doc.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new DocumentNotFoundException("Document with id: " + id + " not found"));
    }

    public PagedResponse<DocumentResponse> getDocuments(int page, int size, String category) {
        List<Document> filtered = documents.stream()
                .filter(doc -> category == null || doc.getCategory().equalsIgnoreCase(category))
                .toList();

        int totalElements = filtered.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        List<DocumentResponse> paginatedData = filtered.stream()
                .skip((long) page * size)
                .limit(size)
                .map(this::mapToResponse)
                .toList();
        return new PagedResponse<>(paginatedData, page, size, totalElements, totalPages);
    }

    public void uploadFile(Long id, MultipartFile multipartFile) throws IOException {
        Document doc = findDocumentEntity(id);
        String fileName = System.currentTimeMillis() + "_" + multipartFile.getOriginalFilename();
        Path filePath = uploadDir.resolve(fileName);
        Files.copy(multipartFile.getInputStream(), filePath);
        doc.setFileName(fileName);
    }

    public Path loadFile(Long id){
        Document doc = findDocumentEntity(id);
        if (doc.getFileName() == null) {
            throw new DocumentNotFoundException("File for document id  " + id + "does not exist");
        }
        return uploadDir.resolve(doc.getFileName());
    }

    private DocumentResponse mapToResponse(Document document) {
        return DocumentResponse.builder()
                .id(document.getId())
                .title(document.getTitle())
                .description(document.getDescription())
                .author(document.getAuthor())
                .category(document.getCategory())
                .createdAt(document.getCreatedAt().toString())
                .fileName(document.getFileName())
                .build();
    }
}

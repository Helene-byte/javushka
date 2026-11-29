package com.bookcatalog.controller;

import com.bookcatalog.dto.CreateDocumentRequest;
import com.bookcatalog.dto.DocumentResponse;
import com.bookcatalog.dto.PagedResponse;
import com.bookcatalog.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

@PostMapping
public ResponseEntity<Map<String, Object>> createDocument(@Valid @RequestBody CreateDocumentRequest request) {
        DocumentResponse created  = documentService.createDocument(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("document", created));
    }

 @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getDocumentById(@PathVariable Long id) {
        DocumentResponse document = documentService.getDocumentById(id);
        return ResponseEntity.ok(Map.of("data", document));
    }

 @GetMapping
    public ResponseEntity<PagedResponse<DocumentResponse>> getAllDocuments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String category
 ) {
        PagedResponse<DocumentResponse> response = documentService.getDocuments(page, size, category);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/file")
    public ResponseEntity<Map<String, Object>> uploadFile(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        documentService.uploadFile(id, file);
        return ResponseEntity.ok(Map.of("message", "File uploaded successfully"));
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) throws IOException {
        var filePath = documentService.loadFile(id);
        var resource = new UrlResource(filePath.toUri());

        if(!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}

package com.bookcatalog.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentResponse {
    private Long id;
    private String title;
    private String description;
    private String author;
    private String category;
    private String createdAt; // Formatted date as string
    private String fileName; // Optional field for uploaded file
}

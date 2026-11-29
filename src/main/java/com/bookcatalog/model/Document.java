package com.bookcatalog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Document {
    private Long id;
    private String title;
    private String description;
    private String author;
    private String category;
    private LocalDateTime createdAt;
    private String fileName; // Optional field for uploaded file
}

package com.mylibrary.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDto {
    private Long id;
    private String title;
    private String author;
    private String category;
    private String description;
    private String summary;
    private String pdfFileName;
    private String pdfUrl;
    private String coverImagePath;
    private long fileSize;
    private LocalDateTime uploadedAt;
    private LocalDateTime lastReadAt;
    private int readCount;
    private int totalPages;
    private UserDto user;
    private UserDto owner;
} 
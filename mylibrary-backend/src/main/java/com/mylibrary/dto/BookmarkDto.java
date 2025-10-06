package com.mylibrary.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookmarkDto {
    private Long id;
    private Long userId;
    private Long bookId;
    private String bookTitle;
    private Integer pageNumber;
    private String title;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
} 
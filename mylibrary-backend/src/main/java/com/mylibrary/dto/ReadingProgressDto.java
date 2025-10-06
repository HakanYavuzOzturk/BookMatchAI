package com.mylibrary.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReadingProgressDto {
    private Long id;
    private Long userId;
    private Long bookId;
    private Integer currentPage;
    private Integer totalPages;
    private LocalDateTime lastReadAt;
    private Integer readingTimeMinutes;
    private Double completionPercentage;
} 
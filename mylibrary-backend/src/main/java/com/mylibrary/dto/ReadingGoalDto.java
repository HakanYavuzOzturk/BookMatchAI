package com.mylibrary.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReadingGoalDto {
    private Long id;
    private Long userId;
    private Integer targetBooks;
    private Integer targetPages;
    private Integer targetMinutes;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean completed;
} 
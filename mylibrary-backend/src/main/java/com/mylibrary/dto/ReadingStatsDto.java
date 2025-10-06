package com.mylibrary.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReadingStatsDto {
    private Integer totalBooksRead;
    private Integer totalPagesRead;
    private Integer totalReadingTimeMinutes;
    private Double averageReadingTimePerDay;
    private Integer completedGoals;
    private Integer currentStreak;
} 
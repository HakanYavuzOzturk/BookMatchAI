package com.mylibrary.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "reading_progress")
public class ReadingProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(name = "current_page", nullable = false)
    private Integer currentPage;

    @Column(name = "total_pages", nullable = false)
    private Integer totalPages;

    @Column(name = "last_read_at", nullable = false)
    private LocalDateTime lastReadAt;

    @Column(name = "reading_time_minutes")
    private Integer readingTimeMinutes;

    @Column(name = "completion_percentage")
    private Double completionPercentage;

    @PrePersist
    @PreUpdate
    protected void calculateCompletionPercentage() {
        if (currentPage != null && totalPages != null && totalPages > 0) {
            this.completionPercentage = (double) currentPage / totalPages * 100;
        }
    }
} 
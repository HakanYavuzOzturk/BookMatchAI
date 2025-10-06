package com.mylibrary.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String title;

    @Column
    private String author;

    @Column
    private String description;

    @Column
    private String category;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "pdf_file_name")
    private String pdfFileName;

    @Column(name = "pdf_file_path")
    private String pdfFilePath;

    @Column(name = "cover_image_path")
    private String coverImagePath;

    @Column(name = "file_size")
    private long fileSize;

    @Column(name = "uploaded_at")
    private LocalDateTime uploadedAt;

    @Column(name = "last_read_at")
    private LocalDateTime lastReadAt;

    @Column(name = "read_count")
    private int readCount;

    @Column(name = "total_pages")
    private Integer totalPages;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToMany(mappedBy = "books")
    private Set<User> users = new HashSet<>();

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
        readCount = 0;
    }

    public void incrementReadCount() {
        this.readCount++;
        this.lastReadAt = LocalDateTime.now();
    }
} 
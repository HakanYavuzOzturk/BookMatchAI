package com.mylibrary.repository;

import com.mylibrary.entity.ReadingProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReadingProgressRepository extends JpaRepository<ReadingProgress, Long> {
    Optional<ReadingProgress> findByUserIdAndBookId(Long userId, Long bookId);
    List<ReadingProgress> findByUserId(Long userId);
    
    @Query("SELECT COALESCE(SUM(rp.readingTimeMinutes), 0) FROM ReadingProgress rp WHERE rp.user.id = :userId")
    Integer getTotalReadingTimeByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COALESCE(SUM(rp.currentPage), 0) FROM ReadingProgress rp WHERE rp.user.id = :userId")
    Integer getTotalPagesReadByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COALESCE(COUNT(DISTINCT rp.book.id), 0) FROM ReadingProgress rp WHERE rp.user.id = :userId AND rp.completionPercentage >= 100")
    Integer getCompletedBookCountByUserId(@Param("userId") Long userId);
} 
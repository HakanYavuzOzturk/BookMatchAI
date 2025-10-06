package com.mylibrary.repository;

import com.mylibrary.entity.ReadingGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReadingGoalRepository extends JpaRepository<ReadingGoal, Long> {
    List<ReadingGoal> findByUserId(Long userId);
    
    @Query("SELECT COALESCE(COUNT(rg), 0) FROM ReadingGoal rg WHERE rg.user.id = :userId AND rg.completed = true")
    Integer getCompletedGoalsCountByUserId(@Param("userId") Long userId);
    
    @Query("SELECT rg FROM ReadingGoal rg WHERE rg.user.id = :userId AND rg.completed = false ORDER BY rg.endDate ASC")
    List<ReadingGoal> findActiveGoalsByUserId(@Param("userId") Long userId);
} 
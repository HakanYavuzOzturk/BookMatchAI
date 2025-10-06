package com.mylibrary.controller;

import com.mylibrary.dto.ReadingProgressDto;
import com.mylibrary.dto.ReadingGoalDto;
import com.mylibrary.dto.ReadingStatsDto;
import com.mylibrary.security.UserPrincipal;
import com.mylibrary.service.ReadingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class ReadingController {

    @Autowired
    private ReadingService readingService;

    @PostMapping("/books/{bookId}/progress")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ReadingProgressDto> updateReadingProgress(
            @PathVariable Long bookId,
            @RequestParam Integer currentPage,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        System.out.println("UPDATE PROGRESS - User ID: " + currentUser.getId() + 
                          ", Username: " + currentUser.getUsername() + 
                          ", Book ID: " + bookId + ", Page: " + currentPage);
        
        ReadingProgressDto progress = readingService.updateReadingProgress(
                currentUser.getId(), bookId, currentPage);
        return ResponseEntity.ok(progress);
    }

    @GetMapping("/books/{bookId}/progress")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ReadingProgressDto> getReadingProgress(
            @PathVariable Long bookId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        System.out.println("GET PROGRESS - User ID: " + currentUser.getId() + 
                          ", Username: " + currentUser.getUsername() + 
                          ", Book ID: " + bookId);
        
        ReadingProgressDto progress = readingService.getReadingProgress(
                currentUser.getId(), bookId);
        return ResponseEntity.ok(progress);
    }

    @PostMapping("/reading-goals")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ReadingGoalDto> createReadingGoal(
            @Valid @RequestBody ReadingGoalDto goalDto,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ReadingGoalDto goal = readingService.createReadingGoal(currentUser.getId(), goalDto);
        return ResponseEntity.ok(goal);
    }

    @GetMapping("/reading-goals")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<ReadingGoalDto>> getReadingGoals(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<ReadingGoalDto> goals = readingService.getReadingGoals(currentUser.getId());
        return ResponseEntity.ok(goals);
    }

    @GetMapping("/reading-stats")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ReadingStatsDto> getReadingStats(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ReadingStatsDto stats = readingService.getReadingStats(currentUser.getId());
        return ResponseEntity.ok(stats);
    }
} 
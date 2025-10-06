package com.mylibrary.service;

import com.mylibrary.dto.ReadingProgressDto;
import com.mylibrary.dto.ReadingGoalDto;
import com.mylibrary.dto.ReadingStatsDto;
import com.mylibrary.entity.ReadingProgress;
import com.mylibrary.entity.ReadingGoal;
import com.mylibrary.entity.User;
import com.mylibrary.entity.Book;
import com.mylibrary.repository.ReadingProgressRepository;
import com.mylibrary.repository.ReadingGoalRepository;
import com.mylibrary.repository.UserRepository;
import com.mylibrary.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReadingService {

    @Autowired
    private ReadingProgressRepository progressRepository;

    @Autowired
    private ReadingGoalRepository goalRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    public ReadingProgressDto updateReadingProgress(Long userId, Long bookId, Integer currentPage) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        ReadingProgress progress = progressRepository.findByUserIdAndBookId(userId, bookId)
                .orElse(new ReadingProgress());

        progress.setUser(user);
        progress.setBook(book);
        progress.setCurrentPage(currentPage);
        progress.setTotalPages(book.getTotalPages());
        progress.setLastReadAt(LocalDateTime.now());

        // Calculate reading time (simplified version)
        if (progress.getReadingTimeMinutes() == null) {
            progress.setReadingTimeMinutes(0);
        }
        progress.setReadingTimeMinutes(progress.getReadingTimeMinutes() + 1);

        // Ensure completion percentage is calculated before saving
        if (progress.getCurrentPage() != null && progress.getTotalPages() != null && progress.getTotalPages() > 0) {
            progress.setCompletionPercentage((double) progress.getCurrentPage() / progress.getTotalPages() * 100);
        }

        progress = progressRepository.save(progress);
        System.out.println("Saved reading progress: " + progress.getCurrentPage() + "/" + progress.getTotalPages() + " = " + progress.getCompletionPercentage() + "%");
        return convertToDto(progress);
    }

    public ReadingProgressDto getReadingProgress(Long userId, Long bookId) {
        return progressRepository.findByUserIdAndBookId(userId, bookId)
                .map(progress -> {
                    System.out.println("Found reading progress: " + progress.getCurrentPage() + "/" + progress.getTotalPages() + " = " + progress.getCompletionPercentage() + "%");
                    return convertToDto(progress);
                })
                .orElseThrow(() -> new RuntimeException("Reading progress not found"));
    }

    public ReadingGoalDto createReadingGoal(Long userId, ReadingGoalDto goalDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ReadingGoal goal = new ReadingGoal();
        goal.setUser(user);
        goal.setTargetBooks(goalDto.getTargetBooks());
        goal.setTargetPages(goalDto.getTargetPages());
        goal.setTargetMinutes(goalDto.getTargetMinutes());
        goal.setStartDate(goalDto.getStartDate());
        goal.setEndDate(goalDto.getEndDate());
        goal.setCompleted(false);

        goal = goalRepository.save(goal);
        return convertToDto(goal);
    }

    public List<ReadingGoalDto> getReadingGoals(Long userId) {
        return goalRepository.findByUserId(userId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public ReadingStatsDto getReadingStats(Long userId) {
        try {
            Integer totalBooksRead = progressRepository.getCompletedBookCountByUserId(userId);
            Integer totalPagesRead = progressRepository.getTotalPagesReadByUserId(userId);
            Integer totalReadingTimeMinutes = progressRepository.getTotalReadingTimeByUserId(userId);
            Integer completedGoals = goalRepository.getCompletedGoalsCountByUserId(userId);

            // Calculate average reading time per day
            List<ReadingProgress> allProgress = progressRepository.findByUserId(userId);
            double averageReadingTimePerDay = 0.0;
            if (!allProgress.isEmpty() && totalReadingTimeMinutes > 0) {
                LocalDateTime firstRead = allProgress.stream()
                        .map(ReadingProgress::getLastReadAt)
                        .filter(date -> date != null)
                        .min(LocalDateTime::compareTo)
                        .orElse(LocalDateTime.now());
                
                long daysBetween = ChronoUnit.DAYS.between(firstRead, LocalDateTime.now()) + 1;
                averageReadingTimePerDay = (double) totalReadingTimeMinutes / daysBetween;
            }

            // Calculate current streak (simplified version)
            int currentStreak = 0;
            final LocalDate today = LocalDate.now();
            for (int i = 0; i <= 365; i++) { // Limit to last year
                final LocalDate checkDate = today.minusDays(i);
                boolean hasReadOnDate = allProgress.stream()
                        .filter(p -> p.getLastReadAt() != null)
                        .anyMatch(p -> p.getLastReadAt().toLocalDate().equals(checkDate));
                if (!hasReadOnDate) break;
                currentStreak++;
            }

            return ReadingStatsDto.builder()
                    .totalBooksRead(totalBooksRead)
                    .totalPagesRead(totalPagesRead)
                    .totalReadingTimeMinutes(totalReadingTimeMinutes)
                    .averageReadingTimePerDay(averageReadingTimePerDay)
                    .completedGoals(completedGoals)
                    .currentStreak(currentStreak)
                    .build();
        } catch (Exception e) {
            // Return default stats if something goes wrong
            return ReadingStatsDto.builder()
                    .totalBooksRead(0)
                    .totalPagesRead(0)
                    .totalReadingTimeMinutes(0)
                    .averageReadingTimePerDay(0.0)
                    .completedGoals(0)
                    .currentStreak(0)
                    .build();
        }
    }

    private ReadingProgressDto convertToDto(ReadingProgress progress) {
        return new ReadingProgressDto(
                progress.getId(),
                progress.getUser().getId(),
                progress.getBook().getId(),
                progress.getCurrentPage(),
                progress.getTotalPages(),
                progress.getLastReadAt(),
                progress.getReadingTimeMinutes(),
                progress.getCompletionPercentage()
        );
    }

    private ReadingGoalDto convertToDto(ReadingGoal goal) {
        return new ReadingGoalDto(
                goal.getId(),
                goal.getUser().getId(),
                goal.getTargetBooks(),
                goal.getTargetPages(),
                goal.getTargetMinutes(),
                goal.getStartDate(),
                goal.getEndDate(),
                goal.getCompleted()
        );
    }
} 
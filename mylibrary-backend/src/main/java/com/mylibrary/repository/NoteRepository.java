package com.mylibrary.repository;

import com.mylibrary.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    
    // Find all notes for a user and book, ordered by page number
    List<Note> findByUserIdAndBookIdOrderByPageNumber(Long userId, Long bookId);
    
    // Find notes for a specific page
    List<Note> findByUserIdAndBookIdAndPageNumber(Long userId, Long bookId, Integer pageNumber);
    
    // Find all notes for a user across all books
    List<Note> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // Find notes by category
    List<Note> findByUserIdAndCategoryOrderByCreatedAtDesc(Long userId, String category);
    
    // Search notes by content, title, or tags
    @Query("SELECT n FROM Note n WHERE n.userId = :userId AND " +
           "(LOWER(n.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(n.content) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(n.tags) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Note> searchNotes(@Param("userId") Long userId, @Param("query") String query);
    
    // Get distinct categories for a user
    @Query("SELECT DISTINCT n.category FROM Note n WHERE n.userId = :userId AND n.category IS NOT NULL")
    List<String> findDistinctCategoriesByUserId(@Param("userId") Long userId);
    
    // Count notes for a user and book
    long countByUserIdAndBookId(Long userId, Long bookId);
    
    // Check if a note exists for a specific page
    boolean existsByUserIdAndBookIdAndPageNumber(Long userId, Long bookId, Integer pageNumber);
    
    // Find notes with specific tags
    @Query("SELECT n FROM Note n WHERE n.userId = :userId AND " +
           "LOWER(n.tags) LIKE LOWER(CONCAT('%', :tag, '%'))")
    List<Note> findByUserIdAndTag(@Param("userId") Long userId, @Param("tag") String tag);
} 
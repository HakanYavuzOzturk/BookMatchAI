package com.mylibrary.repository;

import com.mylibrary.entity.Highlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HighlightRepository extends JpaRepository<Highlight, Long> {
    
    // Find highlights by user and book
    List<Highlight> findByUserIdAndBookIdOrderByPageNumberAsc(Long userId, Long bookId);
    
    // Find highlights by user, book and page
    List<Highlight> findByUserIdAndBookIdAndPageNumberOrderByStartOffsetAsc(Long userId, Long bookId, Integer pageNumber);
    
    // Find all highlights by user
    List<Highlight> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // Find highlight by ID and user (for security)
    Optional<Highlight> findByIdAndUserId(Long id, Long userId);
    
    // Count highlights for a book by user
    long countByUserIdAndBookId(Long userId, Long bookId);
    
    // Count highlights for a page by user
    long countByUserIdAndBookIdAndPageNumber(Long userId, Long bookId, Integer pageNumber);
    
    // Search highlights by text content
    @Query("SELECT h FROM Highlight h WHERE h.userId = :userId AND " +
           "(LOWER(h.selectedText) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(h.note) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Highlight> searchByContent(@Param("userId") Long userId, @Param("searchTerm") String searchTerm);
    
    // Find highlights by color
    List<Highlight> findByUserIdAndColorOrderByCreatedAtDesc(Long userId, String color);
    
    // Delete highlights by book (when book is deleted)
    void deleteByBookId(Long bookId);
    
    // Check if text position overlaps with existing highlight
    @Query("SELECT h FROM Highlight h WHERE h.userId = :userId AND h.bookId = :bookId AND h.pageNumber = :pageNumber AND " +
           "((h.startOffset <= :startOffset AND h.endOffset >= :startOffset) OR " +
           "(h.startOffset <= :endOffset AND h.endOffset >= :endOffset) OR " +
           "(:startOffset <= h.startOffset AND :endOffset >= h.endOffset))")
    List<Highlight> findOverlappingHighlights(@Param("userId") Long userId, @Param("bookId") Long bookId, 
                                             @Param("pageNumber") Integer pageNumber, 
                                             @Param("startOffset") Integer startOffset, 
                                             @Param("endOffset") Integer endOffset);
} 
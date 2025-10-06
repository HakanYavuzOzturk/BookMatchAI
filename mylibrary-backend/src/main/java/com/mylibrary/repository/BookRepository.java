package com.mylibrary.repository;

import com.mylibrary.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByCategory(String category);
    List<Book> findByTitleContainingIgnoreCase(String title);
    List<Book> findByAuthorContainingIgnoreCase(String author);
    
    @Query("SELECT b FROM Book b WHERE b.user.id = ?1")
    List<Book> findByUserId(Long userId);
    
    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Book> searchBooks(@Param("query") String query);
    
    @Query("SELECT DISTINCT b.category FROM Book b")
    List<String> findAllCategories();
    
    @Query("SELECT b FROM Book b ORDER BY b.uploadedAt DESC")
    List<Book> findLatestBooks();
    
    @Query("SELECT b FROM Book b WHERE b.category IN ?1 ORDER BY b.readCount DESC")
    List<Book> findRecommendedBooks(List<String> categories);
    
    @Query("SELECT COUNT(b) FROM Book b WHERE b.user.id = :userId")
    int countByUserId(@Param("userId") Long userId);
} 
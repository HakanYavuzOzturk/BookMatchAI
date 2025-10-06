package com.mylibrary.repository;

import com.mylibrary.entity.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    List<Bookmark> findByUserIdAndBookIdOrderByPageNumberAsc(Long userId, Long bookId);

    List<Bookmark> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Bookmark> findByUserIdAndBookIdAndPageNumber(Long userId, Long bookId, Integer pageNumber);

    @Query("SELECT b FROM Bookmark b WHERE b.user.id = :userId AND b.book.id = :bookId")
    List<Bookmark> findBookmarksByUserAndBook(@Param("userId") Long userId, @Param("bookId") Long bookId);

    boolean existsByUserIdAndBookIdAndPageNumber(Long userId, Long bookId, Integer pageNumber);

    void deleteByUserIdAndBookIdAndPageNumber(Long userId, Long bookId, Integer pageNumber);
} 
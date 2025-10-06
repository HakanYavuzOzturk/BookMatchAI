package com.mylibrary.service;

import com.mylibrary.dto.BookmarkDto;
import com.mylibrary.entity.Bookmark;
import com.mylibrary.entity.Book;
import com.mylibrary.entity.User;
import com.mylibrary.repository.BookmarkRepository;
import com.mylibrary.repository.BookRepository;
import com.mylibrary.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookmarkService {

    @Autowired
    private BookmarkRepository bookmarkRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    public BookmarkDto createBookmark(Long userId, Long bookId, Integer pageNumber, String title, String note) {
        // Check if bookmark already exists for this page
        if (bookmarkRepository.existsByUserIdAndBookIdAndPageNumber(userId, bookId, pageNumber)) {
            throw new RuntimeException("Bookmark already exists for this page");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        Bookmark bookmark = new Bookmark();
        bookmark.setUser(user);
        bookmark.setBook(book);
        bookmark.setPageNumber(pageNumber);
        bookmark.setTitle(title != null ? title : "Page " + pageNumber);
        bookmark.setNote(note);

        Bookmark savedBookmark = bookmarkRepository.save(bookmark);
        return convertToDto(savedBookmark);
    }

    public BookmarkDto updateBookmark(Long bookmarkId, Long userId, String title, String note) {
        Bookmark bookmark = bookmarkRepository.findById(bookmarkId)
                .orElseThrow(() -> new RuntimeException("Bookmark not found"));

        if (!bookmark.getUser().getId().equals(userId)) {
            throw new RuntimeException("Not authorized to update this bookmark");
        }

        bookmark.setTitle(title);
        bookmark.setNote(note);

        Bookmark updatedBookmark = bookmarkRepository.save(bookmark);
        return convertToDto(updatedBookmark);
    }

    public void deleteBookmark(Long bookmarkId, Long userId) {
        Bookmark bookmark = bookmarkRepository.findById(bookmarkId)
                .orElseThrow(() -> new RuntimeException("Bookmark not found"));

        if (!bookmark.getUser().getId().equals(userId)) {
            throw new RuntimeException("Not authorized to delete this bookmark");
        }

        bookmarkRepository.delete(bookmark);
    }

    public void deleteBookmarkByPage(Long userId, Long bookId, Integer pageNumber) {
        bookmarkRepository.deleteByUserIdAndBookIdAndPageNumber(userId, bookId, pageNumber);
    }

    public List<BookmarkDto> getBookmarksByBook(Long userId, Long bookId) {
        List<Bookmark> bookmarks = bookmarkRepository.findByUserIdAndBookIdOrderByPageNumberAsc(userId, bookId);
        return bookmarks.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<BookmarkDto> getAllUserBookmarks(Long userId) {
        List<Bookmark> bookmarks = bookmarkRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return bookmarks.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public boolean isPageBookmarked(Long userId, Long bookId, Integer pageNumber) {
        return bookmarkRepository.existsByUserIdAndBookIdAndPageNumber(userId, bookId, pageNumber);
    }

    private BookmarkDto convertToDto(Bookmark bookmark) {
        BookmarkDto dto = new BookmarkDto();
        dto.setId(bookmark.getId());
        dto.setUserId(bookmark.getUser().getId());
        dto.setBookId(bookmark.getBook().getId());
        dto.setBookTitle(bookmark.getBook().getTitle());
        dto.setPageNumber(bookmark.getPageNumber());
        dto.setTitle(bookmark.getTitle());
        dto.setNote(bookmark.getNote());
        dto.setCreatedAt(bookmark.getCreatedAt());
        dto.setUpdatedAt(bookmark.getUpdatedAt());
        return dto;
    }
} 
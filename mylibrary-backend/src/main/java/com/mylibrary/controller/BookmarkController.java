package com.mylibrary.controller;

import com.mylibrary.dto.BookmarkDto;
import com.mylibrary.dto.MessageResponse;
import com.mylibrary.security.UserPrincipal;
import com.mylibrary.service.BookmarkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookmarks")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class BookmarkController {

    @Autowired
    private BookmarkService bookmarkService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BookmarkDto> createBookmark(
            @RequestParam Long bookId,
            @RequestParam Integer pageNumber,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String note,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        BookmarkDto bookmark = bookmarkService.createBookmark(
                currentUser.getId(), bookId, pageNumber, title, note);
        return ResponseEntity.ok(bookmark);
    }

    @PutMapping("/{bookmarkId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BookmarkDto> updateBookmark(
            @PathVariable Long bookmarkId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String note,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        BookmarkDto bookmark = bookmarkService.updateBookmark(
                bookmarkId, currentUser.getId(), title, note);
        return ResponseEntity.ok(bookmark);
    }

    @DeleteMapping("/{bookmarkId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<MessageResponse> deleteBookmark(
            @PathVariable Long bookmarkId,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        bookmarkService.deleteBookmark(bookmarkId, currentUser.getId());
        return ResponseEntity.ok(new MessageResponse("Bookmark deleted successfully"));
    }

    @DeleteMapping("/book/{bookId}/page/{pageNumber}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<MessageResponse> deleteBookmarkByPage(
            @PathVariable Long bookId,
            @PathVariable Integer pageNumber,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        bookmarkService.deleteBookmarkByPage(currentUser.getId(), bookId, pageNumber);
        return ResponseEntity.ok(new MessageResponse("Bookmark deleted successfully"));
    }

    @GetMapping("/book/{bookId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<BookmarkDto>> getBookmarksByBook(
            @PathVariable Long bookId,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        List<BookmarkDto> bookmarks = bookmarkService.getBookmarksByBook(
                currentUser.getId(), bookId);
        return ResponseEntity.ok(bookmarks);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<BookmarkDto>> getAllUserBookmarks(
            @AuthenticationPrincipal UserPrincipal currentUser) {

        List<BookmarkDto> bookmarks = bookmarkService.getAllUserBookmarks(currentUser.getId());
        return ResponseEntity.ok(bookmarks);
    }

    @GetMapping("/book/{bookId}/page/{pageNumber}/exists")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Boolean> isPageBookmarked(
            @PathVariable Long bookId,
            @PathVariable Integer pageNumber,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        boolean isBookmarked = bookmarkService.isPageBookmarked(
                currentUser.getId(), bookId, pageNumber);
        return ResponseEntity.ok(isBookmarked);
    }
} 
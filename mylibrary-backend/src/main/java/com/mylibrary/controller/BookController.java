package com.mylibrary.controller;

import com.mylibrary.dto.BookDto;
import com.mylibrary.dto.BookUploadRequest;
import com.mylibrary.dto.MessageResponse;
import com.mylibrary.dto.BookRecommendation;
import com.mylibrary.dto.ReadingProgressRequest;
import com.mylibrary.dto.ReadingProgressResponse;
import com.mylibrary.security.UserPrincipal;
import com.mylibrary.service.BookService;
import com.mylibrary.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/books")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class BookController {
    
    private static final Logger logger = LoggerFactory.getLogger(BookController.class);
    
    @Autowired
    private BookService bookService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @PostMapping("/upload")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> uploadBook(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "coverImage", required = false) MultipartFile coverImage,
            @ModelAttribute BookUploadRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        try {
            logger.info("Received book upload request from user: {}", currentUser.getUsername());
            
            // Validate request
            if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new MessageResponse("Title is required"));
            }
            if (request.getAuthor() == null || request.getAuthor().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new MessageResponse("Author is required"));
            }
            if (request.getCategory() == null || request.getCategory().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new MessageResponse("Category is required"));
            }
            
            BookDto bookDto = bookService.uploadBook(file, coverImage, request, currentUser.getId());
            logger.info("Book uploaded successfully: {}", bookDto.getTitle());
            return ResponseEntity.ok(bookDto);
        } catch (Exception e) {
            logger.error("Failed to upload book: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new MessageResponse("Failed to upload book: " + e.getMessage()));
        }
    }
    
    @GetMapping("/my-books")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<BookDto>> getMyBooks(@AuthenticationPrincipal UserPrincipal currentUser) {
        List<BookDto> books = bookService.getUserBooks(currentUser.getId());
        return ResponseEntity.ok(books);
    }
    
    @GetMapping
    public ResponseEntity<List<BookDto>> getAllBooks() {
        List<BookDto> books = bookService.getAllBooks();
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BookDto> getBookById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        BookDto book = bookService.getBookByIdForUser(id, currentUser.getId());
        return ResponseEntity.ok(book);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<BookDto>> searchBooks(@RequestParam String query) {
        List<BookDto> books = bookService.searchBooks(query);
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<BookDto>> getBooksByCategory(@PathVariable String category) {
        List<BookDto> books = bookService.getBooksByCategory(category);
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = bookService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/recommendations")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<BookRecommendation>> getRecommendedBooks(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(value = "refresh", required = false, defaultValue = "false") boolean refresh) {
        List<BookRecommendation> recommendations = bookService.getRecommendedBooks(currentUser.getId(), refresh);
        return ResponseEntity.ok(recommendations);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> deleteBook(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        bookService.deleteBook(id, currentUser.getId());
        return ResponseEntity.ok(new MessageResponse("Book deleted successfully!"));
    }
    
    @GetMapping("/download/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        BookDto book = bookService.getBookByIdForUser(id, currentUser.getId());
        Resource resource = fileStorageService.loadFileAsResource(book.getPdfFileName());
        
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + book.getTitle() + ".pdf\"")
                .body(resource);
    }

    @GetMapping("/pdf/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Resource> viewPdf(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        BookDto book = bookService.getBookByIdForUser(id, currentUser.getId());
        Resource resource = fileStorageService.loadFileAsResource(book.getPdfFileName());
        
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + book.getTitle() + ".pdf\"")
                .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                .header(HttpHeaders.PRAGMA, "no-cache")
                .header(HttpHeaders.EXPIRES, "0")
                .body(resource);
    }

    @GetMapping("/images/{fileName:.+}")
    @PreAuthorize("permitAll()")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        Resource resource = fileStorageService.loadFileAsResource(fileName);
        
        String contentType = "image/jpeg";
        if (fileName.toLowerCase().endsWith(".png")) {
            contentType = "image/png";
        } else if (fileName.toLowerCase().endsWith(".gif")) {
            contentType = "image/gif";
        }
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @PostMapping("/{id}/progress")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> updateReadingProgress(
            @PathVariable Long id,
            @RequestBody ReadingProgressRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        try {
            logger.info("Updating reading progress for book {} by user {}: page {}, progress {}%", 
                       id, currentUser.getUsername(), request.getCurrentPage(), request.getProgress());
            
            bookService.updateReadingProgress(id, currentUser.getId(), request.getCurrentPage(), request.getProgress());
            return ResponseEntity.ok(new MessageResponse("Reading progress updated successfully"));
        } catch (Exception e) {
            logger.error("Failed to update reading progress for book {} by user {}: {}", 
                        id, currentUser.getUsername(), e.getMessage());
            return ResponseEntity.ok(new MessageResponse("Progress update failed (non-critical)"));
        }
    }

    @GetMapping("/{id}/progress")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ReadingProgressResponse> getReadingProgress(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ReadingProgressResponse progress = bookService.getReadingProgress(id, currentUser.getId());
        return ResponseEntity.ok(progress);
    }
} 
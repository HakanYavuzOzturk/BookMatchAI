package com.mylibrary.service;

import com.mylibrary.dto.BookDto;
import com.mylibrary.dto.BookUploadRequest;
import com.mylibrary.dto.BookRecommendation;
import com.mylibrary.dto.ReadingProgressResponse;
import com.mylibrary.dto.UserDto;
import com.mylibrary.entity.Book;
import com.mylibrary.entity.User;
import com.mylibrary.entity.ReadingProgress;
import com.mylibrary.repository.BookRepository;
import com.mylibrary.repository.UserRepository;
import com.mylibrary.repository.ReadingProgressRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookService {
    
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Value("${file.upload-dir}")
    private String uploadDir;
    
    public BookDto uploadBook(MultipartFile file, MultipartFile coverImage, BookUploadRequest request, Long userId) {
        try {
            logger.info("Starting book upload process for user: {}", userId);
            
            if (file == null || file.isEmpty()) {
                throw new RuntimeException("Please select a file to upload");
            }
            
            if (!file.getContentType().equals("application/pdf")) {
                logger.error("Invalid file type: {}", file.getContentType());
                throw new RuntimeException("Only PDF files are allowed!");
            }
            
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> {
                        logger.error("User not found with ID: {}", userId);
                        return new RuntimeException("User not found");
                    });
            
            logger.debug("Storing PDF file...");
            String fileName = fileStorageService.storeFile(file, userId);
            String filePath = Paths.get(uploadDir).toAbsolutePath().normalize()
                    .resolve(fileName).toString();
            
            int totalPages = 0;
            try {
                com.itextpdf.text.pdf.PdfReader reader = new com.itextpdf.text.pdf.PdfReader(filePath);
                totalPages = reader.getNumberOfPages();
                reader.close();
                logger.debug("PDF pages count: {}", totalPages);
            } catch (Exception e) {
                logger.warn("Failed to read PDF page count: {}", e.getMessage());
                totalPages = 0;
            }
            
            String coverImagePath = null;
            if (coverImage != null && !coverImage.isEmpty()) {
                logger.debug("Storing cover image...");
                coverImagePath = fileStorageService.storeFile(coverImage, userId);
            }
            
            Book book = new Book();
            book.setTitle(request.getTitle());
            book.setAuthor(request.getAuthor());
            book.setCategory(request.getCategory());
            book.setDescription(request.getDescription());
            book.setPdfFileName(fileName);
            book.setPdfFilePath(filePath);
            book.setCoverImagePath(coverImagePath);
            book.setFileSize(file.getSize());
            book.setUser(user);
            book.setReadCount(0);
            book.setTotalPages(totalPages);
            book.setSummary(""); // Set empty summary for now
            
            logger.debug("Saving book to database...");
            Book savedBook = bookRepository.save(book);
            logger.info("Book uploaded successfully with ID: {}", savedBook.getId());
            
            return convertToDto(savedBook);
        } catch (Exception e) {
            logger.error("Failed to upload book: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to upload book: " + e.getMessage());
        }
    }
    
    public List<BookDto> getUserBooks(Long userId) {
        List<Book> books = bookRepository.findByUserId(userId);
        return books.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BookDto> getAllBooks() {
        List<Book> books = bookRepository.findAll();
        return books.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public BookDto getBookById(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        
        book.incrementReadCount();
        bookRepository.save(book);
        
        return convertToDto(book);
    }
    
    public BookDto getBookByIdForUser(Long bookId, Long userId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        
        // Check if the user owns this book
        if (!book.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to access this book");
        }
        
        book.incrementReadCount();
        bookRepository.save(book);
        
        return convertToDto(book);
    }
    
    public List<BookDto> searchBooks(String query) {
        List<Book> books = bookRepository.searchBooks(query);
        return books.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BookDto> getBooksByCategory(String category) {
        List<Book> books = bookRepository.findByCategory(category);
        return books.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<String> getAllCategories() {
        return bookRepository.findAllCategories();
    }
    
    @Transactional(readOnly = true)
    public List<BookRecommendation> getRecommendedBooks(Long userId, boolean refresh) {
        // Return empty list for now since OpenAI is disabled
        return new ArrayList<>();
    }
    
    public void deleteBook(Long bookId, Long userId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        
        if (!book.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to delete this book");
        }
        
        fileStorageService.deleteFile(book.getPdfFileName());
        if (book.getCoverImagePath() != null) {
            fileStorageService.deleteFile(book.getCoverImagePath());
        }
        
        bookRepository.delete(book);
    }
    
    private BookDto convertToDto(Book book) {
        BookDto dto = new BookDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setCategory(book.getCategory());
        dto.setDescription(book.getDescription());
        dto.setSummary(book.getSummary());
        dto.setPdfFileName(book.getPdfFileName());
        // Set PDF URL for frontend access
        if (book.getPdfFileName() != null) {
            dto.setPdfUrl("http://localhost:8080/api/books/pdf/" + book.getId());
        }
        if (book.getCoverImagePath() != null) {
            dto.setCoverImagePath("/books/images/" + book.getCoverImagePath());
        }
        dto.setFileSize(book.getFileSize());
        dto.setUploadedAt(book.getUploadedAt());
        dto.setLastReadAt(book.getLastReadAt());
        dto.setReadCount(book.getReadCount());
        dto.setTotalPages(book.getTotalPages());
        if (book.getUser() != null) {
            UserDto userDto = new UserDto();
            userDto.setId(book.getUser().getId());
            userDto.setUsername(book.getUser().getUsername());
            userDto.setEmail(book.getUser().getEmail());
            userDto.setFirstName(book.getUser().getFirstName());
            userDto.setLastName(book.getUser().getLastName());
            dto.setUser(userDto);
        }
        return dto;
    }

    public void updateReadingProgress(Long bookId, Long userId, int currentPage, int progress) {
        try {
            logger.info("Updating reading progress for book {} by user {}: page {}, {}%", 
                       bookId, userId, currentPage, progress);
            
            // Simple implementation - just log for now
            // In a real implementation, you would save to database
            
        } catch (Exception e) {
            logger.error("Failed to update reading progress: {}", e.getMessage());
            throw new RuntimeException("Failed to update reading progress");
        }
    }

    public ReadingProgressResponse getReadingProgress(Long bookId, Long userId) {
        try {
            // Simple implementation - return default values
            // In a real implementation, you would fetch from database
            return new ReadingProgressResponse(1, 0, bookId, false);
            
        } catch (Exception e) {
            logger.error("Failed to get reading progress: {}", e.getMessage());
            return new ReadingProgressResponse(1, 0, bookId, false);
        }
    }
} 
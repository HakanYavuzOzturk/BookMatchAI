package com.mylibrary.service;

import com.mylibrary.dto.HighlightDto;
import com.mylibrary.entity.Book;
import com.mylibrary.entity.Highlight;
import com.mylibrary.repository.BookRepository;
import com.mylibrary.repository.HighlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class HighlightService {

    @Autowired
    private HighlightRepository highlightRepository;

    @Autowired
    private BookRepository bookRepository;

    public HighlightDto createHighlight(Long userId, Long bookId, Integer pageNumber, String selectedText,
                                       Integer startOffset, Integer endOffset, String color, String note, String positionData) {
        // Verify book exists and user has access
        Optional<Book> book = bookRepository.findById(bookId);
        if (book.isEmpty()) {
            throw new RuntimeException("Book not found");
        }

        // Check for overlapping highlights
        List<Highlight> overlapping = highlightRepository.findOverlappingHighlights(userId, bookId, pageNumber, startOffset, endOffset);
        if (!overlapping.isEmpty()) {
            throw new RuntimeException("Text is already highlighted");
        }

        Highlight highlight = new Highlight();
        highlight.setUserId(userId);
        highlight.setBookId(bookId);
        highlight.setPageNumber(pageNumber);
        highlight.setSelectedText(selectedText);
        highlight.setStartOffset(startOffset);
        highlight.setEndOffset(endOffset);
        highlight.setColor(color != null ? color : "#FFFF00");
        highlight.setNote(note);
        highlight.setPositionData(positionData);

        highlight = highlightRepository.save(highlight);
        return convertToDto(highlight, book.get().getTitle());
    }

    public HighlightDto updateHighlight(Long highlightId, Long userId, String color, String note) {
        Optional<Highlight> highlightOpt = highlightRepository.findByIdAndUserId(highlightId, userId);
        if (highlightOpt.isEmpty()) {
            throw new RuntimeException("Highlight not found or access denied");
        }

        Highlight highlight = highlightOpt.get();
        if (color != null) {
            highlight.setColor(color);
        }
        if (note != null) {
            highlight.setNote(note);
        }

        highlight = highlightRepository.save(highlight);

        Optional<Book> book = bookRepository.findById(highlight.getBookId());
        String bookTitle = book.map(Book::getTitle).orElse("Unknown");

        return convertToDto(highlight, bookTitle);
    }

    public void deleteHighlight(Long highlightId, Long userId) {
        Optional<Highlight> highlight = highlightRepository.findByIdAndUserId(highlightId, userId);
        if (highlight.isEmpty()) {
            throw new RuntimeException("Highlight not found or access denied");
        }
        highlightRepository.delete(highlight.get());
    }

    @Transactional(readOnly = true)
    public List<HighlightDto> getHighlightsByBook(Long userId, Long bookId) {
        List<Highlight> highlights = highlightRepository.findByUserIdAndBookIdOrderByPageNumberAsc(userId, bookId);
        
        Optional<Book> book = bookRepository.findById(bookId);
        String bookTitle = book.map(Book::getTitle).orElse("Unknown");

        return highlights.stream()
                .map(highlight -> convertToDto(highlight, bookTitle))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<HighlightDto> getHighlightsByPage(Long userId, Long bookId, Integer pageNumber) {
        List<Highlight> highlights = highlightRepository.findByUserIdAndBookIdAndPageNumberOrderByStartOffsetAsc(userId, bookId, pageNumber);
        
        Optional<Book> book = bookRepository.findById(bookId);
        String bookTitle = book.map(Book::getTitle).orElse("Unknown");

        return highlights.stream()
                .map(highlight -> convertToDto(highlight, bookTitle))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<HighlightDto> getAllUserHighlights(Long userId) {
        List<Highlight> highlights = highlightRepository.findByUserIdOrderByCreatedAtDesc(userId);
        
        return highlights.stream()
                .map(highlight -> {
                    Optional<Book> book = bookRepository.findById(highlight.getBookId());
                    String bookTitle = book.map(Book::getTitle).orElse("Unknown");
                    return convertToDto(highlight, bookTitle);
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<HighlightDto> getHighlightById(Long highlightId, Long userId) {
        Optional<Highlight> highlight = highlightRepository.findByIdAndUserId(highlightId, userId);
        
        if (highlight.isPresent()) {
            Optional<Book> book = bookRepository.findById(highlight.get().getBookId());
            String bookTitle = book.map(Book::getTitle).orElse("Unknown");
            return Optional.of(convertToDto(highlight.get(), bookTitle));
        }
        
        return Optional.empty();
    }

    @Transactional(readOnly = true)
    public List<HighlightDto> searchHighlights(Long userId, String searchTerm) {
        List<Highlight> highlights = highlightRepository.searchByContent(userId, searchTerm);
        
        return highlights.stream()
                .map(highlight -> {
                    Optional<Book> book = bookRepository.findById(highlight.getBookId());
                    String bookTitle = book.map(Book::getTitle).orElse("Unknown");
                    return convertToDto(highlight, bookTitle);
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<HighlightDto> getHighlightsByColor(Long userId, String color) {
        List<Highlight> highlights = highlightRepository.findByUserIdAndColorOrderByCreatedAtDesc(userId, color);
        
        return highlights.stream()
                .map(highlight -> {
                    Optional<Book> book = bookRepository.findById(highlight.getBookId());
                    String bookTitle = book.map(Book::getTitle).orElse("Unknown");
                    return convertToDto(highlight, bookTitle);
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long countHighlightsByBook(Long userId, Long bookId) {
        return highlightRepository.countByUserIdAndBookId(userId, bookId);
    }

    @Transactional(readOnly = true)
    public long countHighlightsByPage(Long userId, Long bookId, Integer pageNumber) {
        return highlightRepository.countByUserIdAndBookIdAndPageNumber(userId, bookId, pageNumber);
    }

    @Transactional(readOnly = true)
    public boolean hasHighlightsOnPage(Long userId, Long bookId, Integer pageNumber) {
        return countHighlightsByPage(userId, bookId, pageNumber) > 0;
    }

    public void deleteHighlightsByBook(Long bookId) {
        highlightRepository.deleteByBookId(bookId);
    }

    private HighlightDto convertToDto(Highlight highlight, String bookTitle) {
        return new HighlightDto(
                highlight.getId(),
                highlight.getUserId(),
                highlight.getBookId(),
                bookTitle,
                highlight.getPageNumber(),
                highlight.getSelectedText(),
                highlight.getStartOffset(),
                highlight.getEndOffset(),
                highlight.getColor(),
                highlight.getNote(),
                highlight.getPositionData(),
                highlight.getCreatedAt(),
                highlight.getUpdatedAt()
        );
    }
} 
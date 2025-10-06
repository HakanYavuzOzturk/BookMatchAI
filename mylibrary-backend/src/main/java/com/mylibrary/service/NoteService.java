package com.mylibrary.service;

import com.mylibrary.dto.NoteDto;
import com.mylibrary.entity.Book;
import com.mylibrary.entity.Note;
import com.mylibrary.entity.User;
import com.mylibrary.repository.BookRepository;
import com.mylibrary.repository.NoteRepository;
import com.mylibrary.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NoteService {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    public NoteDto createNote(Long userId, Long bookId, Integer pageNumber, String title, 
                             String content, String category, String tags, String color) {
        
        // Validate user and book exist
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new RuntimeException("Book not found"));

        Note note = new Note(userId, bookId, pageNumber, title, content);
        note.setCategory(category);
        note.setTags(tags);
        if (color != null && !color.isEmpty()) {
            note.setColor(color);
        }

        Note savedNote = noteRepository.save(note);
        return convertToDto(savedNote, book.getTitle());
    }

    public NoteDto updateNote(Long noteId, String title, String content, String category, 
                             String tags, String color, Long userId) {
        
        Note note = noteRepository.findById(noteId)
            .orElseThrow(() -> new RuntimeException("Note not found"));

        // Check if user owns this note
        if (!note.getUserId().equals(userId)) {
            throw new RuntimeException("You don't have permission to update this note");
        }

        if (title != null) note.setTitle(title);
        if (content != null) note.setContent(content);
        if (category != null) note.setCategory(category);
        if (tags != null) note.setTags(tags);
        if (color != null) note.setColor(color);

        Note updatedNote = noteRepository.save(note);
        
        // Get book title
        Book book = bookRepository.findById(note.getBookId()).orElse(null);
        String bookTitle = book != null ? book.getTitle() : "Unknown Book";
        
        return convertToDto(updatedNote, bookTitle);
    }

    public void deleteNote(Long noteId, Long userId) {
        Note note = noteRepository.findById(noteId)
            .orElseThrow(() -> new RuntimeException("Note not found"));

        // Check if user owns this note
        if (!note.getUserId().equals(userId)) {
            throw new RuntimeException("You don't have permission to delete this note");
        }

        noteRepository.delete(note);
    }

    public List<NoteDto> getNotesByBook(Long userId, Long bookId) {
        List<Note> notes = noteRepository.findByUserIdAndBookIdOrderByPageNumber(userId, bookId);
        
        // Get book title
        Book book = bookRepository.findById(bookId).orElse(null);
        String bookTitle = book != null ? book.getTitle() : "Unknown Book";
        
        return notes.stream()
                .map(note -> convertToDto(note, bookTitle))
                .collect(Collectors.toList());
    }

    public List<NoteDto> getNotesByPage(Long userId, Long bookId, Integer pageNumber) {
        List<Note> notes = noteRepository.findByUserIdAndBookIdAndPageNumber(userId, bookId, pageNumber);
        
        // Get book title
        Book book = bookRepository.findById(bookId).orElse(null);
        String bookTitle = book != null ? book.getTitle() : "Unknown Book";
        
        return notes.stream()
                .map(note -> convertToDto(note, bookTitle))
                .collect(Collectors.toList());
    }

    public List<NoteDto> getAllUserNotes(Long userId) {
        List<Note> notes = noteRepository.findByUserIdOrderByCreatedAtDesc(userId);
        
        return notes.stream()
                .map(note -> {
                    Book book = bookRepository.findById(note.getBookId()).orElse(null);
                    String bookTitle = book != null ? book.getTitle() : "Unknown Book";
                    return convertToDto(note, bookTitle);
                })
                .collect(Collectors.toList());
    }

    public List<NoteDto> getNotesByCategory(Long userId, String category) {
        List<Note> notes = noteRepository.findByUserIdAndCategoryOrderByCreatedAtDesc(userId, category);
        
        return notes.stream()
                .map(note -> {
                    Book book = bookRepository.findById(note.getBookId()).orElse(null);
                    String bookTitle = book != null ? book.getTitle() : "Unknown Book";
                    return convertToDto(note, bookTitle);
                })
                .collect(Collectors.toList());
    }

    public List<NoteDto> searchNotes(Long userId, String query) {
        List<Note> notes = noteRepository.searchNotes(userId, query);
        
        return notes.stream()
                .map(note -> {
                    Book book = bookRepository.findById(note.getBookId()).orElse(null);
                    String bookTitle = book != null ? book.getTitle() : "Unknown Book";
                    return convertToDto(note, bookTitle);
                })
                .collect(Collectors.toList());
    }

    public List<String> getCategories(Long userId) {
        return noteRepository.findDistinctCategoriesByUserId(userId);
    }

    public long countNotesByBook(Long userId, Long bookId) {
        return noteRepository.countByUserIdAndBookId(userId, bookId);
    }

    public boolean hasNotesOnPage(Long userId, Long bookId, Integer pageNumber) {
        return noteRepository.existsByUserIdAndBookIdAndPageNumber(userId, bookId, pageNumber);
    }

    public Optional<NoteDto> getNoteById(Long noteId, Long userId) {
        Optional<Note> noteOpt = noteRepository.findById(noteId);
        
        if (noteOpt.isPresent()) {
            Note note = noteOpt.get();
            
            // Check if user owns this note
            if (!note.getUserId().equals(userId)) {
                return Optional.empty();
            }
            
            Book book = bookRepository.findById(note.getBookId()).orElse(null);
            String bookTitle = book != null ? book.getTitle() : "Unknown Book";
            
            return Optional.of(convertToDto(note, bookTitle));
        }
        
        return Optional.empty();
    }

    private NoteDto convertToDto(Note note, String bookTitle) {
        return new NoteDto(
            note.getId(),
            note.getUserId(),
            note.getBookId(),
            bookTitle,
            note.getPageNumber(),
            note.getTitle(),
            note.getContent(),
            note.getCategory(),
            note.getTags(),
            note.getColor(),
            note.getCreatedAt(),
            note.getUpdatedAt()
        );
    }
} 
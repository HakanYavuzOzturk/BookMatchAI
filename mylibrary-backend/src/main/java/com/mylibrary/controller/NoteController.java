package com.mylibrary.controller;

import com.mylibrary.dto.NoteDto;
import com.mylibrary.security.UserPrincipal;
import com.mylibrary.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin(origins = "http://localhost:3000")
public class NoteController {

    @Autowired
    private NoteService noteService;

    @PostMapping
    public ResponseEntity<NoteDto> createNote(
            @RequestParam Long bookId,
            @RequestParam Integer pageNumber,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String tags,
            @RequestParam(required = false) String color,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        try {
            NoteDto note = noteService.createNote(
                currentUser.getId(), 
                bookId, 
                pageNumber, 
                title, 
                content, 
                category, 
                tags, 
                color
            );
            return ResponseEntity.ok(note);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{noteId}")
    public ResponseEntity<NoteDto> updateNote(
            @PathVariable Long noteId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String tags,
            @RequestParam(required = false) String color,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        try {
            NoteDto note = noteService.updateNote(
                noteId, 
                title, 
                content, 
                category, 
                tags, 
                color, 
                currentUser.getId()
            );
            return ResponseEntity.ok(note);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<Void> deleteNote(
            @PathVariable Long noteId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        try {
            noteService.deleteNote(noteId, currentUser.getId());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<NoteDto>> getNotesByBook(
            @PathVariable Long bookId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        List<NoteDto> notes = noteService.getNotesByBook(currentUser.getId(), bookId);
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/book/{bookId}/page/{pageNumber}")
    public ResponseEntity<List<NoteDto>> getNotesByPage(
            @PathVariable Long bookId,
            @PathVariable Integer pageNumber,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        List<NoteDto> notes = noteService.getNotesByPage(currentUser.getId(), bookId, pageNumber);
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/book/{bookId}/page/{pageNumber}/exists")
    public ResponseEntity<Boolean> hasNotesOnPage(
            @PathVariable Long bookId,
            @PathVariable Integer pageNumber,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        boolean hasNotes = noteService.hasNotesOnPage(currentUser.getId(), bookId, pageNumber);
        return ResponseEntity.ok(hasNotes);
    }

    @GetMapping
    public ResponseEntity<List<NoteDto>> getAllUserNotes(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        List<NoteDto> notes = noteService.getAllUserNotes(currentUser.getId());
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<NoteDto>> getNotesByCategory(
            @PathVariable String category,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        List<NoteDto> notes = noteService.getNotesByCategory(currentUser.getId(), category);
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/search")
    public ResponseEntity<List<NoteDto>> searchNotes(
            @RequestParam String query,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        List<NoteDto> notes = noteService.searchNotes(currentUser.getId(), query);
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        List<String> categories = noteService.getCategories(currentUser.getId());
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/book/{bookId}/count")
    public ResponseEntity<Long> countNotesByBook(
            @PathVariable Long bookId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        long count = noteService.countNotesByBook(currentUser.getId(), bookId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/{noteId}")
    public ResponseEntity<NoteDto> getNoteById(
            @PathVariable Long noteId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        Optional<NoteDto> note = noteService.getNoteById(noteId, currentUser.getId());
        return note.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
} 
package com.mylibrary.controller;

import com.mylibrary.dto.HighlightDto;
import com.mylibrary.security.UserPrincipal;
import com.mylibrary.service.HighlightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/highlights")
@CrossOrigin(origins = "http://localhost:3000")
public class HighlightController {

    @Autowired
    private HighlightService highlightService;

    @PostMapping
    public ResponseEntity<HighlightDto> createHighlight(
            @RequestParam Long bookId,
            @RequestParam Integer pageNumber,
            @RequestParam String selectedText,
            @RequestParam Integer startOffset,
            @RequestParam Integer endOffset,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String note,
            @RequestParam(required = false) String positionData,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        try {
            HighlightDto highlight = highlightService.createHighlight(
                userPrincipal.getId(), bookId, pageNumber, selectedText,
                startOffset, endOffset, color, note, positionData);
            return ResponseEntity.ok(highlight);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{highlightId}")
    public ResponseEntity<HighlightDto> updateHighlight(
            @PathVariable Long highlightId,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String note,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        try {
            HighlightDto highlight = highlightService.updateHighlight(highlightId, userPrincipal.getId(), color, note);
            return ResponseEntity.ok(highlight);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{highlightId}")
    public ResponseEntity<Void> deleteHighlight(
            @PathVariable Long highlightId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        try {
            highlightService.deleteHighlight(highlightId, userPrincipal.getId());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<HighlightDto>> getHighlightsByBook(
            @PathVariable Long bookId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        List<HighlightDto> highlights = highlightService.getHighlightsByBook(userPrincipal.getId(), bookId);
        return ResponseEntity.ok(highlights);
    }

    @GetMapping("/book/{bookId}/page/{pageNumber}")
    public ResponseEntity<List<HighlightDto>> getHighlightsByPage(
            @PathVariable Long bookId,
            @PathVariable Integer pageNumber,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        List<HighlightDto> highlights = highlightService.getHighlightsByPage(userPrincipal.getId(), bookId, pageNumber);
        return ResponseEntity.ok(highlights);
    }

    @GetMapping("/book/{bookId}/page/{pageNumber}/exists")
    public ResponseEntity<Boolean> hasHighlightsOnPage(
            @PathVariable Long bookId,
            @PathVariable Integer pageNumber,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        boolean hasHighlights = highlightService.hasHighlightsOnPage(userPrincipal.getId(), bookId, pageNumber);
        return ResponseEntity.ok(hasHighlights);
    }

    @GetMapping("/book/{bookId}/count")
    public ResponseEntity<Long> countHighlightsByBook(
            @PathVariable Long bookId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        long count = highlightService.countHighlightsByBook(userPrincipal.getId(), bookId);
        return ResponseEntity.ok(count);
    }

    @GetMapping
    public ResponseEntity<List<HighlightDto>> getAllUserHighlights(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        List<HighlightDto> highlights = highlightService.getAllUserHighlights(userPrincipal.getId());
        return ResponseEntity.ok(highlights);
    }

    @GetMapping("/{highlightId}")
    public ResponseEntity<HighlightDto> getHighlightById(
            @PathVariable Long highlightId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        Optional<HighlightDto> highlight = highlightService.getHighlightById(highlightId, userPrincipal.getId());
        if (highlight.isPresent()) {
            return ResponseEntity.ok(highlight.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<HighlightDto>> searchHighlights(
            @RequestParam String q,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        List<HighlightDto> highlights = highlightService.searchHighlights(userPrincipal.getId(), q);
        return ResponseEntity.ok(highlights);
    }

    @GetMapping("/color/{color}")
    public ResponseEntity<List<HighlightDto>> getHighlightsByColor(
            @PathVariable String color,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        List<HighlightDto> highlights = highlightService.getHighlightsByColor(userPrincipal.getId(), color);
        return ResponseEntity.ok(highlights);
    }
} 
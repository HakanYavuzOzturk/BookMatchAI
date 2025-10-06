package com.mylibrary.dto;

public class ReadingProgressResponse {
    private int currentPage;
    private int progress;
    private Long bookId;
    private boolean hasProgress;

    public ReadingProgressResponse() {}

    public ReadingProgressResponse(int currentPage, int progress, Long bookId, boolean hasProgress) {
        this.currentPage = currentPage;
        this.progress = progress;
        this.bookId = bookId;
        this.hasProgress = hasProgress;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public boolean isHasProgress() {
        return hasProgress;
    }

    public void setHasProgress(boolean hasProgress) {
        this.hasProgress = hasProgress;
    }
} 
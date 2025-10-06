package com.mylibrary.dto;

public class ReadingProgressRequest {
    private int currentPage;
    private int progress;

    public ReadingProgressRequest() {}

    public ReadingProgressRequest(int currentPage, int progress) {
        this.currentPage = currentPage;
        this.progress = progress;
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
} 
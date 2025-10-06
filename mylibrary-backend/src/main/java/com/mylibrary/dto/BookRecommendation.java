package com.mylibrary.dto;

import java.util.List;

public class BookRecommendation {
    private String category;
    private List<RecommendedBook> books;

    public BookRecommendation() {
    }

    public BookRecommendation(String category, List<RecommendedBook> books) {
        this.category = category;
        this.books = books;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<RecommendedBook> getBooks() {
        return books;
    }

    public void setBooks(List<RecommendedBook> books) {
        this.books = books;
    }

    public static class RecommendedBook {
        private String title;
        private String author;
        private String summary;

        public RecommendedBook() {
        }

        public RecommendedBook(String title, String author, String summary) {
            this.title = title;
            this.author = author;
            this.summary = summary;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getAuthor() {
            return author;
        }

        public void setAuthor(String author) {
            this.author = author;
        }

        public String getSummary() {
            return summary;
        }

        public void setSummary(String summary) {
            this.summary = summary;
        }
    }
} 
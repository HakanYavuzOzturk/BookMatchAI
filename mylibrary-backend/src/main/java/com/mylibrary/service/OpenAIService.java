package com.mylibrary.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import okhttp3.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import org.springframework.web.client.RestTemplate;
import com.mylibrary.dto.BookRecommendation;
import com.mylibrary.entity.Book;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.LinkedHashMap;

@Service
public class OpenAIService {

    private static final Logger logger = LoggerFactory.getLogger(OpenAIService.class);
    private static final int MAX_TOKENS = 4000; // Safe limit for GPT-4
    private static final int MAX_SUMMARY_LENGTH = 2000; // Characters

    private final RestTemplate restTemplate;
    private final String apiKey;
    private final String apiUrl;

    private final OkHttpClient client;
    private final Gson gson;

    public OpenAIService(
            @Value("${openai.api.key}") String apiKey,
            @Value("${openai.api.url}") String apiUrl) {
        this.restTemplate = new RestTemplate();
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }

    public String generateBookSummary(String pdfPath) {
        // Temporarily disabled
        return "";
    }

    public List<BookRecommendation> generateBookRecommendations(List<Book> userBooks) {
        // Temporarily disabled
        return new ArrayList<>();
    }

    private String extractIntelligentContent(String pdfFilePath) throws IOException {
        File pdfFile = new File(pdfFilePath);

        try (PDDocument document = org.apache.pdfbox.Loader.loadPDF(pdfFile)) {
            int totalPages = document.getNumberOfPages();
            logger.info("PDF has {} pages", totalPages);

            PDFTextStripper pdfStripper = new PDFTextStripper();
            StringBuilder extractedContent = new StringBuilder();

            int startPage = Math.min(3, totalPages);
            int endPage = Math.min(5, totalPages);

            if (totalPages > 0) {
                pdfStripper.setStartPage(startPage);
                pdfStripper.setEndPage(endPage);
                String beginningText = pdfStripper.getText(document);
                extractedContent.append("=== KİTABIN BAŞLANGIÇ KISMI ===\n");
                extractedContent.append(limitText(beginningText, 2000));
                extractedContent.append("\n\n");
            }

            if (totalPages > 10) {
                int middleStart = totalPages / 2 - 1;
                int middleEnd = Math.min(middleStart + 2, totalPages);

                pdfStripper.setStartPage(middleStart);
                pdfStripper.setEndPage(middleEnd);
                String middleText = pdfStripper.getText(document);
                extractedContent.append("=== KİTABIN ORTA KISMI ===\n");
                extractedContent.append(limitText(middleText, 1500));
                extractedContent.append("\n\n");
            }

            if (totalPages > 5) {
                int endStart = Math.max(totalPages - 2, 1);

                pdfStripper.setStartPage(endStart);
                pdfStripper.setEndPage(totalPages);
                String endText = pdfStripper.getText(document);
                extractedContent.append("=== KİTABIN SON KISMI ===\n");
                extractedContent.append(limitText(endText, 1500));
            }

            if (totalPages > 20) {
                extractedContent.append("\n\n=== BÖLÜM BAŞLIKLARI (Tahmini) ===\n");
                for (int i = 1; i <= Math.min(totalPages, 30); i += 5) {
                    pdfStripper.setStartPage(i);
                    pdfStripper.setEndPage(i);
                    String pageText = pdfStripper.getText(document);
                    String[] lines = pageText.split("\n");

                    for (String line : lines) {
                        line = line.trim();
                        if (line.length() > 5 && line.length() < 100 &&
                                (line.toUpperCase().equals(line) || line.matches("^(Bölüm|BÖLÜM|Chapter|CHAPTER).*"))) {
                            extractedContent.append("- ").append(line).append("\n");
                            break;
                        }
                    }
                }
            }

            String finalContent = extractedContent.toString();
            logger.info("Extracted {} characters from PDF", finalContent.length());

            if (finalContent.length() > 16000) {
                finalContent = finalContent.substring(0, 16000) + "\n... (içerik kısaltıldı)";
            }

            return finalContent;
        }
    }

    private String limitText(String text, int maxLength) {
        if (text == null)
            return "";
        if (text.length() <= maxLength)
            return text;

        int cutPoint = text.lastIndexOf(".", maxLength);
        if (cutPoint < maxLength * 0.8) {
            cutPoint = maxLength;
        }

        return text.substring(0, cutPoint) + "...";
    }
}
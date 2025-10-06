package com.mylibrary.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PostConstruct;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.UUID;
import java.util.concurrent.*;

@Service
public class FileStorageService {
    
    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);
    
    @Value("${file.upload-dir}")
    private String uploadDir;
    
    private final ExecutorService executorService;
    private Path fileStorageLocation;
    
    public FileStorageService() {
        this.executorService = Executors.newFixedThreadPool(5);
    }
    
    @PostConstruct
    public void init() {
        try {
            fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(fileStorageLocation);
            logger.info("File storage location initialized: {}", fileStorageLocation);
        } catch (Exception e) {
            logger.error("Could not create upload directory: {}", e.getMessage());
            throw new RuntimeException("Could not create upload directory!", e);
        }
    }
    
    public String storeFile(MultipartFile file, Long userId) {
        try {
            if (file == null) {
                throw new RuntimeException("Failed to store file - file is null");
            }
            
            if (file.getOriginalFilename() == null || file.getOriginalFilename().contains("..")) {
                throw new RuntimeException("Invalid file name");
            }
            
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFilename = UUID.randomUUID().toString() + "_" + userId + fileExtension;
            
            Path targetLocation = fileStorageLocation.resolve(newFilename);
            logger.debug("Storing file: {} to location: {}", originalFilename, targetLocation);
            
            // Use CompletableFuture for async file copy with timeout
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                try (InputStream inputStream = file.getInputStream()) {
                    Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    throw new CompletionException(e);
                }
            }, executorService);
            
            // Wait for the operation to complete with a timeout
            try {
                future.get(5, TimeUnit.MINUTES);
                logger.info("File stored successfully: {}", newFilename);
                return newFilename;
            } catch (InterruptedException | ExecutionException | TimeoutException e) {
                future.cancel(true);
                logger.error("File upload failed: {}", e.getMessage());
                throw new RuntimeException("File upload timed out or failed. Please try again!", e);
            }
        } catch (Exception ex) {
            logger.error("Could not store file: {}", ex.getMessage());
            throw new RuntimeException("Could not store file. Please try again!", ex);
        }
    }
    
    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = fileStorageLocation.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists()) {
                return resource;
            } else {
                logger.error("File not found: {}", fileName);
                throw new RuntimeException("File not found: " + fileName);
            }
        } catch (MalformedURLException ex) {
            logger.error("File not found: {}", fileName);
            throw new RuntimeException("File not found: " + fileName, ex);
        }
    }
    
    public void deleteFile(String fileName) {
        try {
            Path filePath = fileStorageLocation.resolve(fileName).normalize();
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                logger.info("File deleted successfully: {}", fileName);
            } else {
                logger.warn("File does not exist: {}", fileName);
            }
        } catch (IOException ex) {
            logger.error("Could not delete file: {}", fileName);
            throw new RuntimeException("Could not delete file: " + fileName, ex);
        }
    }
} 
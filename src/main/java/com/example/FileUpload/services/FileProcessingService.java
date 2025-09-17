package com.example.FileUpload.services;

import java.io.*;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.FileUpload.dto.FileProcessingResponse;
import com.example.FileUpload.exceptions.FileValidationException;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

@Service
public class FileProcessingService {
    private static final Logger logger = LoggerFactory.getLogger(FileProcessingService.class);

    private static final String[] ALLOWED_FILE_TYPES = {".txt", ".csv"};
    
    // Using ConcurrentHashMap to ensure thread-safe access in case multiple uploads happen at the same time
    private Map<String, FileProcessingResponse> inMemoryDatabase = new ConcurrentHashMap<>();

    public FileProcessingResponse processFile(MultipartFile file) {
        String filename = file.getOriginalFilename();
        logger.info("Starting processing for file: {}", filename);

        validateFileType(file);
        logger.info("File type validated for: {}", filename);

        int lines = 0;
        int words = 0;
        try {
            // Handling processing for CSV files
            if (filename.toLowerCase().endsWith(".csv")) {
                logger.info("Delegating to CSV processor for file: {}", filename);
                int[] counts = processCsvFile(file);
                lines = counts[0];
                words = counts[1];
            } else { // Handling processing for TXT files
                logger.info("Delegating to TXT processor for file: {}", filename);
                int[] counts = processTxtFile(file);
                lines = counts[0];
                words = counts[1];
            }

            logger.info("Finished processing file: {}. Lines: {}, Words: {}", filename, lines, words);
        } catch (IOException | CsvValidationException e) {
            logger.error("Error processing file {}: {}", filename, e.getMessage());
            throw new RuntimeException("Error reading or parsing file", e);
        }

        String id = UUID.randomUUID().toString();
        // Save to in-memory database
        FileProcessingResponse record = saveToDatabase(id, filename, lines, words);
        logger.info("Saved processed file '{}' to in-memory database with ID: {}", filename, id);

        return record;
    }

    private int[] processTxtFile(MultipartFile file) throws IOException {
        int lines = 0;
        int words = 0;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines++;
                words += line.trim().isEmpty() ? 0 : line.trim().split("\\s+").length;
            }
        }
        return new int[]{lines, words};
    }

    private int[] processCsvFile(MultipartFile file) throws IOException, CsvValidationException {
        int lines = 0;
        int words = 0;

        try (
            Reader reader = new InputStreamReader(file.getInputStream());
            CSVReader csvReader = new CSVReader(reader)) {
            
            String[] row;
            while ((row = csvReader.readNext()) != null) {
                lines++;
                words += row.length;
            }
        }
        return new int[]{lines, words};
    }

    private FileProcessingResponse saveToDatabase(String id, String filename, int lines, int words) {
        FileProcessingResponse record = new FileProcessingResponse(filename, lines, words);
        inMemoryDatabase.put(id, record);
        return record;
    }

    private void validateFileType(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null || !isAllowedFile(filename)) {
            logger.warn("File validation failed for: {}", filename);
            throw new FileValidationException("File type is not allowed. Please upload .txt or .csv files only.");
        }
    }

    private boolean isAllowedFile(String filename) {
        String lowercaseFileName = filename.toLowerCase();
        for (String fileType : ALLOWED_FILE_TYPES) {
            if (lowercaseFileName.endsWith(fileType)) {
                return true;
            }
        }
        return false;
    }
}

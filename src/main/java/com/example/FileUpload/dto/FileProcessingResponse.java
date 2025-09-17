package com.example.FileUpload.dto;

public class FileProcessingResponse {
    private String filename;
    private int lines;
    private int words;

    public FileProcessingResponse(String filename, int lines, int words) {
        this.filename = filename;
        this.lines = lines;
        this.words = words;
    }

    // Getters
    public String getFilename() { 
        return filename; 
    }
    public int getLines() { 
        return lines; 
    }
    public int getWords() { 
        return words; 
    }
}

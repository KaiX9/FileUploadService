package com.example.FileUpload.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.FileUpload.dto.FileProcessingResponse;
import com.example.FileUpload.services.FileProcessingService;

@RestController
@RequestMapping("/api/v1")
public class FileUploadController {
    private static final Logger logger = LoggerFactory.getLogger(FileUploadController.class);

    private final FileProcessingService fileProcessingSvc;

    public FileUploadController(FileProcessingService fileProcessingSvc) {
        this.fileProcessingSvc = fileProcessingSvc;
    }

    @PostMapping("/upload")
    public ResponseEntity<FileProcessingResponse> uploadFileForProcessing(@RequestParam("file") MultipartFile uploadedFile) {
        String filename = uploadedFile.getOriginalFilename();
        logger.info("Received upload request for file: {}", filename);
        
        return ResponseEntity.ok(fileProcessingSvc.processFile(uploadedFile));
    }
}

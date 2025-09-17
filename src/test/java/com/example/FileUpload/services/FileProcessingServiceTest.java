package com.example.FileUpload.services;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import com.example.FileUpload.dto.FileProcessingResponse;
import com.example.FileUpload.exceptions.FileValidationException;

public class FileProcessingServiceTest {
    private FileProcessingService fileProcessingSvc;

    @BeforeEach
    void setUp() {
        fileProcessingSvc = new FileProcessingService();
    }

    @Test
    void testProcessTxtFile() throws Exception {
        String content = "This is a test\nThis is another test\nAnother line";
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.txt", "text/plain", content.getBytes()
        );

        FileProcessingResponse response = fileProcessingSvc.processFile(file);
    
        assertEquals(3, response.getLines());
        assertEquals(10, response.getWords());
        assertEquals("test.txt", response.getFilename());
    }

    @Test
    void testProcessCsvFile() throws Exception {
        String content = "this,is,a,test\ntesting,1,2,3\nnice";
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.csv", "text/csv", content.getBytes()
        );

        FileProcessingResponse response = fileProcessingSvc.processFile(file);

        assertEquals(3, response.getLines());
        assertEquals(9, response.getWords());
        assertEquals("test.csv", response.getFilename());
    }

    @Test
    void testInvalidFileType() {
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.pdf", "application/pdf", new byte[0]
        );

        assertThrows(FileValidationException.class, () -> fileProcessingSvc.processFile(file));
    }

    @Test
    void testEmptyTxtFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file", "empty.txt", "text/plain", new byte[0]
        );

        FileProcessingResponse response = fileProcessingSvc.processFile(file);
    
        assertEquals(0, response.getLines());
        assertEquals(0, response.getWords());
        assertEquals("empty.txt", response.getFilename());
    }

    @Test
    void testTxtFileWithEmptyLines() throws Exception {
        String content = "Line one\n\nLine three\n";
        MockMultipartFile file = new MockMultipartFile(
            "file", "test.txt", "text/plain", content.getBytes()
        );

        FileProcessingResponse response = fileProcessingSvc.processFile(file);
    
        assertEquals(3, response.getLines());
        assertEquals(4, response.getWords());
        assertEquals("test.txt", response.getFilename());
    }
}

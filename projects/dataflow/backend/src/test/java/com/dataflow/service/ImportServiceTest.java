package com.dataflow.service;

import com.dataflow.entity.User;
import com.dataflow.exception.ApiException;
import com.dataflow.repository.ImportErrorRepository;
import com.dataflow.repository.ImportJobRepository;
import com.dataflow.repository.ImportedRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ImportServiceTest {
    private final ImportJobRepository jobs = mock(ImportJobRepository.class);
    private final ImportedRecordRepository records = mock(ImportedRecordRepository.class);
    private final ImportErrorRepository errors = mock(ImportErrorRepository.class);
    private final JobLauncher jobLauncher = mock(JobLauncher.class);
    private final Job csvImportJob = mock(Job.class);

    @TempDir
    Path tempDir;

    private ImportService importService;

    @BeforeEach
    void setUp() throws IOException {
        importService = new ImportService(jobs, records, errors, jobLauncher, csvImportJob, tempDir.toString());
    }

    @Test
    void rejectsEmptyCsvFile() throws Exception {
        MockMultipartFile file = csvFile("customers.csv", "");

        assertRejected(file, "El archivo está vacío");
    }

    @Test
    void rejectsCsvWithoutHeaderRow() throws Exception {
        MockMultipartFile file = csvFile("customers.csv", "Alice,alice@example.com\n");

        assertRejected(file, "Las columnas obligatorias son name y email");
    }

    @Test
    void rejectsCsvMissingNameColumn() throws Exception {
        MockMultipartFile file = csvFile("customers.csv", "email\nalice@example.com\n");

        assertRejected(file, "Las columnas obligatorias son name y email");
    }

    @Test
    void rejectsCsvMissingEmailColumn() throws Exception {
        MockMultipartFile file = csvFile("customers.csv", "name\nAlice\n");

        assertRejected(file, "Las columnas obligatorias son name y email");
    }

    @Test
    void rejectsFilesWithUnsupportedExtension() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "customers.txt", "text/plain", "name,email\nAlice,alice@example.com\n".getBytes()
        );

        assertRejected(file, "Solo se permiten archivos CSV");
    }

    @Test
    void rejectsFilesLargerThanTenMegabytes() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getOriginalFilename()).thenReturn("customers.csv");
        when(file.getSize()).thenReturn(10L * 1024 * 1024 + 1);

        assertRejected(file, "El archivo supera el límite de 10 MB");
    }

    private MockMultipartFile csvFile(String fileName, String content) {
        return new MockMultipartFile("file", fileName, "text/csv", content.getBytes());
    }

    private void assertRejected(MultipartFile file, String expectedMessage) throws Exception {
        ApiException exception = assertThrows(
                ApiException.class,
                () -> importService.upload(file, new User())
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertEquals(expectedMessage, exception.getMessage());
        verify(jobs, never()).save(any());
        verify(jobLauncher, never()).run(any(Job.class), any(JobParameters.class));
    }
}

package com.dataflow.batch;

import com.dataflow.entity.ImportJob;
import com.dataflow.entity.ImportStatus;
import com.dataflow.repository.ImportErrorRepository;
import com.dataflow.repository.ImportJobRepository;
import com.dataflow.repository.ImportedRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:csv-import-job-integration;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.batch.jdbc.initialize-schema=always",
        "spring.batch.job.enabled=false"
})
class CsvImportJobIntegrationTest {
    @DynamicPropertySource
    static void configureJwtSecret(DynamicPropertyRegistry registry) {
        byte[] keyBytes = new byte[48];
        new SecureRandom().nextBytes(keyBytes);
        String encodedKey = Base64.getEncoder().encodeToString(keyBytes);
        registry.add("app.jwt.secret", () -> encodedKey);
    }

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    @Qualifier("csvImportJob")
    private Job csvImportJob;

    @Autowired
    private ImportJobRepository importJobRepository;

    @Autowired
    private ImportedRecordRepository importedRecordRepository;

    @Autowired
    private ImportErrorRepository importErrorRepository;

    @TempDir
    Path tempDir;

    @Test
    void processesValidCsvAndPersistsRecordsAndCounters() throws Exception {
        Path csvFile = tempDir.resolve("valid-customers.csv");
        Files.writeString(csvFile, """
                name,email,age
                Ana Perez,ana.perez@example.com,28
                Bruno Diaz,bruno.diaz@example.com,34
                Carla Ruiz,carla.ruiz@example.com,41
                """, StandardCharsets.UTF_8);

        ImportJob importJob = new ImportJob();
        importJob.setFileName(csvFile.getFileName().toString());
        importJob.setFilePath(csvFile.toAbsolutePath().toString());
        importJob.setTotalRecords(3);
        ImportJob savedJob = importJobRepository.saveAndFlush(importJob);

        JobExecution execution = jobLauncher.run(csvImportJob,
                new JobParametersBuilder()
                        .addLong("importId", savedJob.getId())
                        .addString("filePath", csvFile.toAbsolutePath().toString())
                        .addLong("timestamp", System.nanoTime())
                        .toJobParameters());

        assertEquals(org.springframework.batch.core.BatchStatus.COMPLETED, execution.getStatus(),
                () -> "Job failures: " + execution.getAllFailureExceptions());

        ImportJob persistedJob = importJobRepository.findById(savedJob.getId()).orElseThrow();
        var records = importedRecordRepository.findByImportJob(persistedJob);
        var errors = importErrorRepository.findByImportJobOrderByRowNumberAsc(persistedJob);

        assertEquals(ImportStatus.COMPLETED, persistedJob.getStatus());
        assertEquals(3, persistedJob.getProcessedRecords());
        assertEquals(3, persistedJob.getSuccessfulRecords());
        assertEquals(0, persistedJob.getRejectedRecords());
        assertEquals(3, records.size());
        assertTrue(errors.isEmpty());
        assertTrue(records.stream().allMatch(record ->
                record.getImportJob().getId().equals(persistedJob.getId())));
    }

    @Test
    void processesMixedCsvAndPersistsValidRecordsAndRejectionReasons() throws Exception {
        Path csvFile = tempDir.resolve("mixed-customers.csv");
        Files.writeString(csvFile, """
                name,email,age
                Ana Perez,ana.perez@example.com,28
                Bruno Diaz,bruno.diaz@example.com,34
                Email Invalido,email-invalido,41
                ,nombre.vacio@example.com,22
                Edad Negativa,edad.negativa@example.com,-1
                Ana Perez Duplicada,ana.perez@example.com,28
                """, StandardCharsets.UTF_8);

        ImportJob importJob = new ImportJob();
        importJob.setFileName(csvFile.getFileName().toString());
        importJob.setFilePath(csvFile.toAbsolutePath().toString());
        importJob.setTotalRecords(6);
        ImportJob savedJob = importJobRepository.saveAndFlush(importJob);

        JobExecution execution = jobLauncher.run(csvImportJob,
                new JobParametersBuilder()
                        .addLong("importId", savedJob.getId())
                        .addString("filePath", csvFile.toAbsolutePath().toString())
                        .addLong("timestamp", System.nanoTime())
                        .toJobParameters());

        assertEquals(org.springframework.batch.core.BatchStatus.COMPLETED, execution.getStatus(),
                () -> "Job failures: " + execution.getAllFailureExceptions());

        ImportJob persistedJob = importJobRepository.findById(savedJob.getId()).orElseThrow();
        var records = importedRecordRepository.findByImportJob(persistedJob);
        var errors = importErrorRepository.findByImportJobOrderByRowNumberAsc(persistedJob);

        assertEquals(ImportStatus.COMPLETED, persistedJob.getStatus());
        assertEquals(6, persistedJob.getProcessedRecords());
        assertEquals(2, persistedJob.getSuccessfulRecords());
        assertEquals(4, persistedJob.getRejectedRecords());
        assertEquals(2, records.size());
        assertEquals(Set.of("ana.perez@example.com", "bruno.diaz@example.com"),
                records.stream().map(record -> record.getEmail()).collect(java.util.stream.Collectors.toSet()));
        assertEquals(4, errors.size());
        assertEquals(List.of(4, 5, 6, 7), errors.stream().map(error -> error.getRowNumber()).toList());
        assertEquals(List.of(
                        "El email tiene un formato inválido",
                        "El campo nombre es obligatorio",
                        "La edad debe ser un número entero no negativo",
                        "Registro duplicado: el email ya fue importado"),
                errors.stream().map(error -> error.getReason()).toList());
    }
}

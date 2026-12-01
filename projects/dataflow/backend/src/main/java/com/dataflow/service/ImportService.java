package com.dataflow.service;

import com.dataflow.entity.*;
import com.dataflow.exception.ApiException;
import com.dataflow.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

@Service
public class ImportService {
    private static final Logger log = LoggerFactory.getLogger(ImportService.class);
    private final ImportJobRepository jobs;
    private final ImportedRecordRepository records;
    private final ImportErrorRepository errors;
    private final JobLauncher jobLauncher;
    private final Job csvImportJob;
    private final Path uploadDir;

    public ImportService(ImportJobRepository jobs, ImportedRecordRepository records,
                         ImportErrorRepository errors, JobLauncher jobLauncher,
                         Job csvImportJob, @Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.jobs = jobs;
        this.records = records;
        this.errors = errors;
        this.jobLauncher = jobLauncher;
        this.csvImportJob = csvImportJob;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath();
        Files.createDirectories(this.uploadDir);
    }

    public ImportJob upload(MultipartFile file, User user) {
        if (file.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "El archivo está vacío");
        if (!file.getOriginalFilename().toLowerCase().endsWith(".csv")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Solo se permiten archivos CSV");
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El archivo supera el límite de 10 MB");
        }
        Path target;
        try (InputStream input = file.getInputStream()) {
            String safeName = System.currentTimeMillis() + "_" + Path.of(file.getOriginalFilename()).getFileName();
            target = uploadDir.resolve(safeName);
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar el archivo");
        }

        int dataRows;
        try (BufferedReader reader = Files.newBufferedReader(target)) {
            String header = reader.readLine();
            if (header == null) throw new ApiException(HttpStatus.BAD_REQUEST, "El archivo no contiene columnas");
            Set<String> columns = new HashSet<>();
            for (String column : header.replace("\uFEFF", "").split(",")) {
                columns.add(column.trim().toLowerCase());
            }
            if (!columns.contains("name") || !columns.contains("email")) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Las columnas obligatorias son name y email");
            }
            dataRows = (int) reader.lines().filter(line -> !line.isBlank()).count();
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No se pudo leer el archivo");
        }

        ImportJob job = new ImportJob();
        job.setFileName(file.getOriginalFilename());
        job.setFilePath(target.toString());
        job.setTotalRecords(dataRows);
        job.setUser(user);
        job = jobs.save(job);
        runAsync(job.getId(), target.toString());
        return job;
    }

    @Async
    public void runAsync(Long importId, String path) {
        ImportJob job = jobs.findById(importId).orElseThrow();
        job.setStatus(ImportStatus.PROCESSING);
        try {
            jobs.save(job);
            var parameters = new JobParametersBuilder()
                    .addLong("importId", importId)
                    .addString("filePath", path)
                    .addLong("timestamp", System.currentTimeMillis())
                    .toJobParameters();
            jobLauncher.run(csvImportJob, parameters);
        } catch (Exception ex) {
            log.error("No se pudo ejecutar el Job de importación {}", importId, ex);
            job.setStatus(ImportStatus.FAILED);
            job.setCompletedAt(Instant.now());
            job.setErrorMessage(ex.getMessage());
            jobs.save(job);
        }
    }

    public List<ImportJob> history(User user) {
        return jobs.findByUserOrderByCreatedAtDesc(user);
    }

    public ImportJob detail(User user, Long id) {
        return jobs.findByIdAndUser(id, user)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Importación no encontrada"));
    }

    public List<ImportedRecord> records(ImportJob job) { return records.findByImportJob(job); }
    public List<ImportError> errors(ImportJob job) { return errors.findByImportJobOrderByRowNumberAsc(job); }
}

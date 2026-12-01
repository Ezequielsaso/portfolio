package com.dataflow.batch;

import com.dataflow.entity.ImportError;
import com.dataflow.entity.ImportJob;
import com.dataflow.entity.ImportStatus;
import com.dataflow.entity.ImportedRecord;
import com.dataflow.repository.ImportErrorRepository;
import com.dataflow.repository.ImportJobRepository;
import com.dataflow.repository.ImportedRecordRepository;
import org.springframework.batch.core.*;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Configuration
public class BatchConfig {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private final ImportJobRepository jobs;
    private final ImportedRecordRepository records;
    private final ImportErrorRepository errors;

    public BatchConfig(ImportJobRepository jobs, ImportedRecordRepository records, ImportErrorRepository errors) {
        this.jobs = jobs;
        this.records = records;
        this.errors = errors;
    }

    @Bean
    @StepScope
    public FlatFileItemReader<CsvRow> csvReader(@Value("#{jobParameters['filePath']}") String filePath) throws IOException {
        Map<String, Integer> columns = new HashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath))) {
            String header = reader.readLine();
            if (header == null) {
                throw new IllegalArgumentException("El archivo CSV no contiene encabezado");
            }
            String[] names = header.replace("\uFEFF", "").split(",", -1);
            for (int i = 0; i < names.length; i++) {
                columns.put(names[i].trim().toLowerCase(), i);
            }
        }

        return new FlatFileItemReaderBuilder<CsvRow>()
                .name("csvReader")
                .resource(new FileSystemResource(filePath))
                .linesToSkip(1)
                .lineMapper((line, lineNumber) -> {
                    String[] values = line.split(",", -1);
                    CsvRow row = new CsvRow();
                    row.setName(value(values, columns.get("name")));
                    row.setEmail(value(values, columns.get("email")));
                    row.setPhone(value(values, columns.get("phone")));
                    row.setAge(value(values, columns.get("age")));
                    row.setRowNumber(lineNumber);
                    row.setRawRecord(line);
                    return row;
                })
                .build();
    }

    private static String value(String[] values, Integer index) {
        return index == null || index >= values.length ? "" : values[index].trim();
    }

    @Bean
    public ItemProcessor<CsvRow, CsvProcessingResult> csvProcessor() {
        return row -> {
            if (row.getName() == null || row.getName().isBlank()) {
                return new CsvProcessingResult(row, null, "El campo nombre es obligatorio");
            }
            if (row.getEmail() == null || row.getEmail().isBlank()) {
                return new CsvProcessingResult(row, null, "El campo email es obligatorio");
            }
            if (!EMAIL.matcher(row.getEmail()).matches()) {
                return new CsvProcessingResult(row, null, "El email tiene un formato inválido");
            }
            ImportedRecord record = new ImportedRecord();
            record.setName(row.getName());
            record.setEmail(row.getEmail().toLowerCase());
            record.setPhone(row.getPhone().isBlank() ? null : row.getPhone());
            record.setSourceRowNumber(row.getRowNumber());
            record.setSourceRecord(row.getRawRecord());
            if (row.getAge() != null && !row.getAge().isBlank()) {
                try {
                    int age = Integer.parseInt(row.getAge());
                    if (age < 0) throw new NumberFormatException();
                    record.setAge(age);
                } catch (NumberFormatException ex) {
                    return new CsvProcessingResult(row, null, "La edad debe ser un número entero no negativo");
                }
            }
            return new CsvProcessingResult(row, record, null);
        };
    }

    @Bean
    public ItemWriter<CsvProcessingResult> csvWriter() {
        return items -> {
            ImportJob importJob = currentImportJob();
            Set<String> emailsInChunk = new HashSet<>();
            for (CsvProcessingResult result : items) {
                if (!result.isValid()) {
                    CsvRow row = result.source();
                    saveError(importJob, row.getRowNumber(), row.getRawRecord(), result.error());
                    continue;
                }
                ImportedRecord record = result.record();
                if (!emailsInChunk.add(record.getEmail())
                        || records.existsByImportJobAndEmail(importJob, record.getEmail())) {
                    saveError(importJob, record.getSourceRowNumber(), record.getSourceRecord(),
                            "Registro duplicado: el email ya fue importado");
                    continue;
                }
                record.setImportJob(importJob);
                records.save(record);
            }
        };
    }

    @Bean
    public Step csvStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                        FlatFileItemReader<CsvRow> csvReader, ItemWriter<CsvProcessingResult> csvWriter) {
        return new StepBuilder("csvStep", jobRepository)
                .<CsvRow, CsvProcessingResult>chunk(100, transactionManager)
                .reader(csvReader)
                .processor(csvProcessor())
                .writer(csvWriter)
                .listener(new StepExecutionListener() {
                    @Override
                    public void beforeStep(StepExecution stepExecution) {
                        ImportJob job = jobs.findById(stepExecution.getJobParameters().getLong("importId"))
                                .orElseThrow();
                        job.setStatus(ImportStatus.PROCESSING);
                        jobs.save(job);
                    }

                    @Override
                    public ExitStatus afterStep(StepExecution stepExecution) {
                        ImportJob job = jobs.findById(stepExecution.getJobParameters().getLong("importId"))
                                .orElseThrow();
                        job.setProcessedRecords(job.getTotalRecords());
                        job.setSuccessfulRecords(records.findByImportJob(job).size());
                        job.setRejectedRecords(errors.findByImportJobOrderByRowNumberAsc(job).size());
                        jobs.save(job);
                        return stepExecution.getExitStatus();
                    }
                })
                .build();
    }

    private ImportJob currentImportJob() {
        StepExecution stepExecution = StepSynchronizationManager.getContext().getStepExecution();
        return jobs.findById(stepExecution.getJobParameters().getLong("importId")).orElseThrow();
    }

    private void saveError(ImportJob job, int rowNumber, String rawRecord, String reason) {
        ImportError error = new ImportError();
        error.setImportJob(job);
        error.setRowNumber(rowNumber);
        error.setRawRecord(rawRecord);
        error.setReason(reason);
        errors.save(error);
    }

    @Bean
    public Job csvImportJob(JobRepository jobRepository, Step csvStep) {
        return new JobBuilder("csvImportJob", jobRepository)
                .listener(new JobExecutionListener() {
                    @Override
                    public void afterJob(JobExecution jobExecution) {
                        ImportJob job = jobs.findById(jobExecution.getJobParameters().getLong("importId"))
                                .orElseThrow();
                        job.setStatus(jobExecution.getStatus() == BatchStatus.COMPLETED
                                ? ImportStatus.COMPLETED : ImportStatus.FAILED);
                        job.setCompletedAt(Instant.now());
                        jobs.save(job);
                    }
                })
                .start(csvStep)
                .build();
    }
}

package com.dataflow.dto;

import com.dataflow.entity.ImportError;
import com.dataflow.entity.ImportJob;
import com.dataflow.entity.ImportedRecord;
import com.dataflow.entity.User;
import java.time.Instant;

public final class ImportDtos {
    private ImportDtos() {}

    public record JobResponse(Long id, String fileName, String status, Instant createdAt,
                              Instant completedAt, int totalRecords, int processedRecords,
                              int successfulRecords, int rejectedRecords, String errorMessage) {
        public static JobResponse from(ImportJob job) {
            return new JobResponse(job.getId(), job.getFileName(), job.getStatus().name(),
                    job.getCreatedAt(), job.getCompletedAt(), job.getTotalRecords(),
                    job.getProcessedRecords(), job.getSuccessfulRecords(),
                    job.getRejectedRecords(), job.getErrorMessage());
        }
    }

    public record RecordResponse(Long id, String name, String email, String phone, Integer age, Instant createdAt) {
        public static RecordResponse from(ImportedRecord record) {
            return new RecordResponse(record.getId(), record.getName(), record.getEmail(),
                    record.getPhone(), record.getAge(), record.getCreatedAt());
        }
    }

    public record ErrorResponse(Long id, int rowNumber, String rawRecord, String reason) {
        public static ErrorResponse from(ImportError error) {
            return new ErrorResponse(error.getId(), error.getRowNumber(),
                    error.getRawRecord(), error.getReason());
        }
    }

    public record UserResponse(Long id, String name, String email, String role, Instant createdAt) {
        public static UserResponse from(User user) {
            return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                    user.getRole().name(), user.getCreatedAt());
        }
    }
}

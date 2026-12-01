package com.dataflow.repository;

import com.dataflow.entity.ImportJob;
import com.dataflow.entity.ImportedRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ImportedRecordRepository extends JpaRepository<ImportedRecord, Long> {
    List<ImportedRecord> findByImportJob(ImportJob importJob);
    boolean existsByImportJobAndEmail(ImportJob importJob, String email);
}

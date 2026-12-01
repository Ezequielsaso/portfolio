package com.dataflow.repository;

import com.dataflow.entity.ImportError;
import com.dataflow.entity.ImportJob;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ImportErrorRepository extends JpaRepository<ImportError, Long> {
    List<ImportError> findByImportJobOrderByRowNumberAsc(ImportJob importJob);
}

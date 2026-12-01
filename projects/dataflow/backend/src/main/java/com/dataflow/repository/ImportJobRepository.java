package com.dataflow.repository;

import com.dataflow.entity.ImportJob;
import com.dataflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ImportJobRepository extends JpaRepository<ImportJob, Long> {
    List<ImportJob> findByUserOrderByCreatedAtDesc(User user);
    Optional<ImportJob> findByIdAndUser(Long id, User user);
}

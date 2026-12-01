package com.dataflow.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "import_errors")
public class ImportError {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int rowNumber;
    @Column(length = 4000) private String rawRecord;
    @Column(nullable = false, length = 1000) private String reason;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "import_job_id", nullable = false)
    private ImportJob importJob;

    public Long getId() { return id; }
    public int getRowNumber() { return rowNumber; }
    public void setRowNumber(int rowNumber) { this.rowNumber = rowNumber; }
    public String getRawRecord() { return rawRecord; }
    public void setRawRecord(String rawRecord) { this.rawRecord = rawRecord; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public ImportJob getImportJob() { return importJob; }
    public void setImportJob(ImportJob importJob) { this.importJob = importJob; }
}

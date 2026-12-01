package com.dataflow.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "imported_records", uniqueConstraints = @UniqueConstraint(columnNames = {"import_job_id", "email"}))
public class ImportedRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String name;
    @Column(nullable = false) private String email;
    private String phone;
    private Integer age;
    private String extraData;
    @Transient private int sourceRowNumber;
    @Transient private String sourceRecord;
    private Instant createdAt = Instant.now();
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "import_job_id", nullable = false)
    private ImportJob importJob;

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getExtraData() { return extraData; }
    public void setExtraData(String extraData) { this.extraData = extraData; }
    public int getSourceRowNumber() { return sourceRowNumber; }
    public void setSourceRowNumber(int sourceRowNumber) { this.sourceRowNumber = sourceRowNumber; }
    public String getSourceRecord() { return sourceRecord; }
    public void setSourceRecord(String sourceRecord) { this.sourceRecord = sourceRecord; }
    public Instant getCreatedAt() { return createdAt; }
    public ImportJob getImportJob() { return importJob; }
    public void setImportJob(ImportJob importJob) { this.importJob = importJob; }
}

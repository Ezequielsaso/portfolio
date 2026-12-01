package com.dataflow.batch;

import com.dataflow.repository.ImportErrorRepository;
import com.dataflow.repository.ImportJobRepository;
import com.dataflow.repository.ImportedRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class CsvProcessorTest {
    private ItemProcessor<CsvRow, CsvProcessingResult> processor;

    @BeforeEach
    void setUp() {
        BatchConfig batchConfig = new BatchConfig(
                mock(ImportJobRepository.class),
                mock(ImportedRecordRepository.class),
                mock(ImportErrorRepository.class));
        processor = batchConfig.csvProcessor();
    }

    @Test
    void validRowProducesValidResultAndImportedRecord() throws Exception {
        CsvProcessingResult result = processor.process(row("Ana Perez", "ANA@example.com", "32"));

        assertTrue(result.isValid());
        assertNull(result.error());
        assertNotNull(result.record());
        assertEquals("Ana Perez", result.record().getName());
        assertEquals("ana@example.com", result.record().getEmail());
        assertEquals(32, result.record().getAge());
    }

    @Test
    void invalidEmailIsRejectedWithClearReason() throws Exception {
        CsvProcessingResult result = processor.process(row("Ana Perez", "invalid-email", "32"));

        assertFalse(result.isValid());
        assertNull(result.record());
        assertEquals("El email tiene un formato inválido", result.error());
    }

    @Test
    void blankNameIsRejectedWithClearReason() throws Exception {
        CsvProcessingResult result = processor.process(row("  ", "ana@example.com", "32"));

        assertFalse(result.isValid());
        assertNull(result.record());
        assertEquals("El campo nombre es obligatorio", result.error());
    }

    @Test
    void blankEmailIsRejectedWithClearReason() throws Exception {
        CsvProcessingResult result = processor.process(row("Ana Perez", "", "32"));

        assertFalse(result.isValid());
        assertNull(result.record());
        assertEquals("El campo email es obligatorio", result.error());
    }

    @Test
    void negativeAgeIsRejectedWithClearReason() throws Exception {
        CsvProcessingResult result = processor.process(row("Ana Perez", "ana@example.com", "-1"));

        assertFalse(result.isValid());
        assertNull(result.record());
        assertEquals("La edad debe ser un número entero no negativo", result.error());
    }

    @Test
    void nonNumericAgeIsRejectedWithClearReason() throws Exception {
        CsvProcessingResult result = processor.process(row("Ana Perez", "ana@example.com", "treinta"));

        assertFalse(result.isValid());
        assertNull(result.record());
        assertEquals("La edad debe ser un número entero no negativo", result.error());
    }

    private CsvRow row(String name, String email, String age) {
        CsvRow row = new CsvRow();
        row.setName(name);
        row.setEmail(email);
        row.setPhone("");
        row.setAge(age);
        row.setRowNumber(2);
        row.setRawRecord(name + "," + email + "," + age);
        return row;
    }
}

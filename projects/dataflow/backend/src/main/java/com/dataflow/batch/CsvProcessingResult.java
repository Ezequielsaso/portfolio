package com.dataflow.batch;

import com.dataflow.entity.ImportedRecord;

public record CsvProcessingResult(CsvRow source, ImportedRecord record, String error) {
    public boolean isValid() {
        return error == null;
    }
}

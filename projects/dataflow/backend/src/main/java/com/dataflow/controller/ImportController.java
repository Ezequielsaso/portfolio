package com.dataflow.controller;

import com.dataflow.entity.ImportJob;
import com.dataflow.entity.User;
import com.dataflow.dto.ImportDtos.ErrorResponse;
import com.dataflow.dto.ImportDtos.JobResponse;
import com.dataflow.dto.ImportDtos.RecordResponse;
import com.dataflow.service.AuthService;
import com.dataflow.service.ImportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/imports")
public class ImportController {
    private final ImportService importService;
    private final AuthService authService;

    public ImportController(ImportService importService, AuthService authService) {
        this.importService = importService;
        this.authService = authService;
    }

    private User user(Authentication authentication) {
        return authService.currentUser(authentication.getName());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public JobResponse upload(@RequestParam("file") MultipartFile file, Authentication authentication) {
        return JobResponse.from(importService.upload(file, user(authentication)));
    }

    @GetMapping
    public List<JobResponse> history(Authentication authentication) {
        return importService.history(user(authentication)).stream().map(JobResponse::from).toList();
    }

    @GetMapping("/{id}")
    public Map<String, Object> detail(@PathVariable Long id, Authentication authentication) {
        User user = user(authentication);
        ImportJob job = importService.detail(user, id);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("job", JobResponse.from(job));
        response.put("records", importService.records(job).stream().map(RecordResponse::from).toList());
        response.put("errors", importService.errors(job).stream().map(ErrorResponse::from).toList());
        return response;
    }

    @GetMapping("/{id}/errors/report")
    public ResponseEntity<byte[]> errorReport(@PathVariable Long id, Authentication authentication) {
        ImportJob job = importService.detail(user(authentication), id);
        StringBuilder csv = new StringBuilder("row_number,reason,raw_record\n");
        for (var error : importService.errors(job)) {
            csv.append(error.getRowNumber()).append(',')
               .append(csvField(error.getReason())).append(',')
               .append(csvField(error.getRawRecord())).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=import-errors-" + id + ".csv")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String csvField(String value) {
        String field = value == null ? "" : value;
        int offset = 0;
        while (offset < field.length()) {
            int codePoint = field.codePointAt(offset);
            int characterType = Character.getType(codePoint);
            if (!Character.isWhitespace(codePoint)
                    && !Character.isSpaceChar(codePoint)
                    && !Character.isISOControl(codePoint)
                    && codePoint != '\uFEFF'
                    && characterType != Character.FORMAT) {
                break;
            }
            offset += Character.charCount(codePoint);
        }

        if (offset < field.length() && "=+-@".indexOf(field.codePointAt(offset)) >= 0) {
            field = "'" + field;
        }
        return "\"" + field.replace("\"", "\"\"") + "\"";
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(Authentication authentication) {
        var jobs = importService.history(user(authentication));
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalImports", jobs.size());
        stats.put("totalSuccessful", jobs.stream().mapToInt(ImportJob::getSuccessfulRecords).sum());
        stats.put("totalRejected", jobs.stream().mapToInt(ImportJob::getRejectedRecords).sum());
        stats.put("processing", jobs.stream().filter(job -> job.getStatus() == com.dataflow.entity.ImportStatus.PROCESSING).count());
        stats.put("recent", jobs.stream().limit(5).map(JobResponse::from).toList());
        return stats;
    }
}

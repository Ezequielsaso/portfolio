package com.dataflow.controller;

import com.dataflow.entity.ImportJob;
import com.dataflow.entity.ImportError;
import com.dataflow.entity.ImportStatus;
import com.dataflow.entity.User;
import com.dataflow.service.AuthService;
import com.dataflow.service.ImportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;
import java.util.List;

class ImportControllerTest {
    private final ImportService importService = mock(ImportService.class);
    private final AuthService authService = mock(AuthService.class);
    private MockMvc mockMvc;
    private User user;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new ImportController(importService, authService)).build();
        user = new User();
        user.setEmail("user@example.com");
        when(authService.currentUser("user@example.com")).thenReturn(user);
    }

    @Test
    void dashboardReturnsRecentImportsAsDtos() throws Exception {
        ImportJob job = mock(ImportJob.class);
        when(job.getId()).thenReturn(42L);
        when(job.getFileName()).thenReturn("customers.csv");
        when(job.getStatus()).thenReturn(ImportStatus.COMPLETED);
        when(job.getTotalRecords()).thenReturn(12);
        when(job.getSuccessfulRecords()).thenReturn(10);
        when(job.getRejectedRecords()).thenReturn(2);
        when(importService.history(user)).thenReturn(List.of(job));

        mockMvc.perform(get("/api/imports/dashboard")
                        .principal(new UsernamePasswordAuthenticationToken("user@example.com", "N/A")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalImports").value(1))
                .andExpect(jsonPath("$.recent[0].id").value(42))
                .andExpect(jsonPath("$.recent[0].fileName").value("customers.csv"))
                .andExpect(jsonPath("$.recent[0].status").value("COMPLETED"))
                .andExpect(jsonPath("$.recent[0].totalRecords").value(12))
                .andExpect(jsonPath("$.recent[0].successfulRecords").value(10))
                .andExpect(jsonPath("$.recent[0].rejectedRecords").value(2))
                .andExpect(jsonPath("$.recent[0].user").doesNotExist())
                .andExpect(jsonPath("$.recent[0].filePath").doesNotExist());
    }

    @Test
    void errorReportNeutralizesFormulaPrefixesAfterWhitespaceAndControls() throws Exception {
        List<ImportError> errors = List.of(
                error(2, "=1+1", "=HYPERLINK(\"https://x.test/a,b\",\"click\")"),
                error(3, "  \t+SUM(1,2)", "\r-1+1"),
                error(4, "\uFEFF@SUM(1,1)", " normal, \"quoted\"")
        );
        mockErrorReport(errors);

        String expected = "row_number,reason,raw_record\n"
                + "2,\"'=1+1\",\"'=HYPERLINK(\"\"https://x.test/a,b\"\",\"\"click\"\")\"\n"
                + "3,\"'  \t+SUM(1,2)\",\"'\r-1+1\"\n"
                + "4,\"'\uFEFF@SUM(1,1)\",\" normal, \"\"quoted\"\"\"\n";

        mockMvc.perform(get("/api/imports/42/errors/report")
                        .principal(new UsernamePasswordAuthenticationToken("user@example.com", "N/A")))
                .andExpect(status().isOk())
                .andExpect(content().string(expected));

        assertEquals("=1+1", errors.get(0).getReason());
        assertEquals("=HYPERLINK(\"https://x.test/a,b\",\"click\")", errors.get(0).getRawRecord());
        assertEquals("  \t+SUM(1,2)", errors.get(1).getReason());
        assertEquals("\r-1+1", errors.get(1).getRawRecord());
    }

    @Test
    void errorReportPreservesNormalValuesAndCsvEscaping() throws Exception {
        ImportError error = error(5, "Email inválido, \"formato\"", "Ana,ana@example.com");
        mockErrorReport(List.of(error));

        mockMvc.perform(get("/api/imports/42/errors/report")
                        .principal(new UsernamePasswordAuthenticationToken("user@example.com", "N/A")))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "row_number,reason,raw_record\n"
                                + "5,\"Email inválido, \"\"formato\"\"\",\"Ana,ana@example.com\"\n"
                ));

        assertEquals("Email inválido, \"formato\"", error.getReason());
        assertEquals("Ana,ana@example.com", error.getRawRecord());
    }

    private ImportError error(int rowNumber, String reason, String rawRecord) {
        ImportError error = new ImportError();
        error.setRowNumber(rowNumber);
        error.setReason(reason);
        error.setRawRecord(rawRecord);
        return error;
    }

    private void mockErrorReport(List<ImportError> errors) {
        ImportJob job = mock(ImportJob.class);
        when(importService.detail(user, 42L)).thenReturn(job);
        when(importService.errors(job)).thenReturn(errors);
    }
}

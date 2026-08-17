package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.dto.report.ProcessorEntryExportRow;
import com.regpub.clientcapture.dto.report.ProcessorEntryReportResponse;
import com.regpub.clientcapture.service.ResearchEntryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ResearchEntryService researchEntryService;

    @InjectMocks
    private ReportController reportController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(reportController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(),
                        new ByteArrayHttpMessageConverter())
                .build();
    }

    @Test
    @DisplayName("GET /api/reports/processor-entries → returns paginated data")
    void processorEntries() throws Exception {
        ProcessorEntryReportResponse resp = new ProcessorEntryReportResponse();
        resp.setEntryId(1L);
        resp.setCountry("India");

        Page<ProcessorEntryReportResponse> page = new PageImpl<>(
                List.of(resp), PageRequest.of(0, 10), 1);
        when(researchEntryService.getProcessorEntryReports(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/reports/processor-entries")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].country").value("India"));
    }

    @Test
    @DisplayName("GET /api/reports/export?format=csv → returns CSV file")
    void export_csv() throws Exception {
        when(researchEntryService.getProcessorEntryExportRows()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/reports/export").param("format", "csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=processor-entry-report.csv"));
    }

    @Test
    @DisplayName("GET /api/reports/export?format=xlsx → returns Excel file")
    void export_xlsx() throws Exception {
        when(researchEntryService.getProcessorEntryExportRows()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/reports/export").param("format", "xlsx"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=processor-entry-report.xlsx"));
    }

    @Test
    @DisplayName("GET /api/reports/export (default) → returns Excel file")
    void export_default() throws Exception {
        when(researchEntryService.getProcessorEntryExportRows()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/reports/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=processor-entry-report.xlsx"));
    }

    @Test
    @DisplayName("GET /api/reports/export?format=csv with data → CSV contains header")
    void export_csv_withData() throws Exception {
        ProcessorEntryExportRow row = new ProcessorEntryExportRow();
        row.setTaskId(1L);
        row.setCountry("USA");
        when(researchEntryService.getProcessorEntryExportRows()).thenReturn(List.of(row));

        mockMvc.perform(get("/api/reports/export").param("format", "csv"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Entry ID,Task ID,Status,Country")));
    }
}

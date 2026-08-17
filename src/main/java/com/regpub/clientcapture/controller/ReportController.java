package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.dto.report.ProcessorEntryExportRow;
import com.regpub.clientcapture.service.ResearchEntryService;
import com.regpub.clientcapture.util.CsvExportUtil;
import com.regpub.clientcapture.util.ExcelExportUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.regpub.clientcapture.dto.report.ProcessorEntryReportResponse;
import org.springframework.data.domain.Page;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ResearchEntryService researchEntryService;

    public ReportController(ResearchEntryService researchEntryService) {
        this.researchEntryService = researchEntryService;
    }
    @GetMapping("/processor-entries")
    public Page<ProcessorEntryReportResponse> processorEntries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return researchEntryService.getProcessorEntryReports(page, size);
    }

    @GetMapping("/processor-entries/all")
    public List<ProcessorEntryReportResponse> processorEntriesAll() {
        return researchEntryService.getAllProcessorEntryReports();
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam(defaultValue = "xlsx") String format) {
        List<ProcessorEntryExportRow> rows = researchEntryService.getProcessorEntryExportRows();

        if ("csv".equalsIgnoreCase(format)) {
            byte[] csv = CsvExportUtil.generateProcessorEntryCsv(rows);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=processor-entry-report.csv")
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .body(csv);
        }

        byte[] excel = ExcelExportUtil.generateProcessorEntryExcel(rows);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=processor-entry-report.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excel);
    }
}

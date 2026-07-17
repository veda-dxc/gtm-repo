package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.dto.report.PageResponse;
import com.regpub.clientcapture.dto.report.ProcessorEntryReportResponse;
import com.regpub.clientcapture.dto.report.ReportResponse;
import com.regpub.clientcapture.service.ReportService;
import com.regpub.clientcapture.service.ResearchEntryService;
import com.regpub.clientcapture.util.ExcelExportUtil;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService service;
    private final ResearchEntryService researchEntryService;

    public ReportController(ReportService service, ResearchEntryService researchEntryService) {
        this.service = service;
        this.researchEntryService = researchEntryService;
    }

    @GetMapping("/submissions")
    public Page<ReportResponse> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getAllSubmissions(page, size);
    }

    @GetMapping("/processor-entries")
    public PageResponse<ProcessorEntryReportResponse> processorEntries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ProcessorEntryReportResponse> result = researchEntryService.getProcessorEntryReports(page, size);
        return PageResponse.from(result);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String condition,
            @RequestParam(required = false) Long processorId) {

        java.util.List<ReportResponse> reports;
        if (processorId != null) {
            reports = service.getByProcessor(processorId, 0, Integer.MAX_VALUE).getContent();
        } else if (country != null && !country.isEmpty()) {
            reports = service.getByCountry(country, 0, Integer.MAX_VALUE).getContent();
        } else if (condition != null && !condition.isEmpty()) {
            reports = service.getByCondition(condition, 0, Integer.MAX_VALUE).getContent();
        } else {
            reports = service.getAllSubmissions(0, Integer.MAX_VALUE).getContent();
        }

        byte[] data = ExcelExportUtil.generateExcel(reports);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(org.springframework.http.ContentDisposition.attachment().filename("reports.xlsx").build());
        headers.setContentLength(data.length);

        return new ResponseEntity<>(data, HttpStatus.OK);
    }

    @GetMapping
    public PageResponse<ProcessorEntryReportResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ProcessorEntryReportResponse> result = researchEntryService.getProcessorEntryReports(page, size);
        return PageResponse.from(result);
    }
}

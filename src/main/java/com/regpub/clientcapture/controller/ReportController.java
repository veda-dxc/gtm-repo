package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.dto.report.PageResponse;
import com.regpub.clientcapture.dto.report.ProcessorEntryReportResponse;
import com.regpub.clientcapture.dto.report.ReportResponse;
import com.regpub.clientcapture.service.ReportService;
import com.regpub.clientcapture.service.ResearchEntryService;
import org.springframework.data.domain.Page;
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
}

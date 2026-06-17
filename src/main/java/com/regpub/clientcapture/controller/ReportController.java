
package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.dto.report.ReportResponse;
import com.regpub.clientcapture.service.ReportService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/submissions")
    public Page<ReportResponse> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getAllSubmissions(page, size);
    }
}

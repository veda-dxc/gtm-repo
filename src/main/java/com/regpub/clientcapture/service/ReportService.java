
package com.regpub.clientcapture.service;

import com.regpub.clientcapture.dto.report.ReportResponse;
import org.springframework.data.domain.Page;

import java.util.Map;

public interface ReportService {

    Page<ReportResponse> getAllSubmissions(int page, int size);

    Page<ReportResponse> getByCountry(String country, int page, int size);

    Page<ReportResponse> getByCondition(String condition, int page, int size);
    Page<ReportResponse> getByProcessor(Long processorId, int page, int size);

    Map<String, Long> getSummary();
}

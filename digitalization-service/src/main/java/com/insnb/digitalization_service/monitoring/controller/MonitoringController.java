package com.insnb.digitalization_service.monitoring.controller;

import com.insnb.digitalization_service.monitoring.dto.response.DashboardResponse;
import com.insnb.digitalization_service.monitoring.dto.response.DocumentErrorResponse;
import com.insnb.digitalization_service.monitoring.dto.response.DocumentMonitoringDetailResponse;
import com.insnb.digitalization_service.monitoring.dto.response.DocumentMonitoringResponse;
import com.insnb.digitalization_service.monitoring.service.IMonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/v1/monitoring")
@RequiredArgsConstructor
public class MonitoringController {

    private final IMonitoringService monitoringService;

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {
        return monitoringService.getDashboard();
    }

    @GetMapping("/documents")
    public Page<DocumentMonitoringResponse> getDocuments(
            @PageableDefault(
                    page = 0,
                    size = 20,
                    sort = "registerDate",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {
        return monitoringService.getDocuments(pageable);
    }

    @GetMapping("/documents/{id}")
    public DocumentMonitoringDetailResponse getDocumentDetail(
            @PathVariable UUID id
    ) {
        return monitoringService.getDocumentDetail(id);
    }

    @GetMapping("/documents/errors")
    public List<DocumentErrorResponse> getDocumentErrors() {
        return monitoringService.getDocumentErrors();
    }

}

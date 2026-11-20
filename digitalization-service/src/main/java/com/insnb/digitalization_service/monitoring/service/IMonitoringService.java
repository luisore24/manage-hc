package com.insnb.digitalization_service.monitoring.service;

import com.insnb.digitalization_service.monitoring.dto.response.DashboardResponse;
import com.insnb.digitalization_service.monitoring.dto.response.DocumentErrorResponse;
import com.insnb.digitalization_service.monitoring.dto.response.DocumentMonitoringResponse;
import com.insnb.digitalization_service.monitoring.dto.response.DocumentMonitoringDetailResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;
import java.util.List;

public interface IMonitoringService {

    DashboardResponse getDashboard();

    Page<DocumentMonitoringResponse> getDocuments(
            Pageable pageable
    );
//
    DocumentMonitoringDetailResponse getDocumentDetail(UUID documentId);
//
//    Page<DocumentMonitoringResponse> getDocumentsWithErrors(
//            Pageable pageable
//    );

    List<DocumentErrorResponse> getDocumentErrors();

}

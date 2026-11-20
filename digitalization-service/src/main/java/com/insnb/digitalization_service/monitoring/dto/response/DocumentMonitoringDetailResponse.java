package com.insnb.digitalization_service.monitoring.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentMonitoringDetailResponse {

    private UUID id;
    private String originalName;
    private String mimeType;
    private Long bytesSize;
    private Integer quantityPage;
    private String registerDate;
    private String currentStatus;

    private Long totalJobs;

    private List<JobDetailResponse> jobs;
}
package com.insnb.digitalization_service.monitoring.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentMonitoringResponse {

    private UUID id;

    private String originalName;

    private Instant registerDate;

    private Integer quantityPage;

    private Long totalJobs;

    private String currentStatus;

    private String ocrStatus;

    private String aiStatus;

    private BigDecimal aiConfidence;
}

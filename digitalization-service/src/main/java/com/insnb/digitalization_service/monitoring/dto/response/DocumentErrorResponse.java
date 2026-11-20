package com.insnb.digitalization_service.monitoring.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentErrorResponse {

    private UUID documentId;
    private String originalName;

    private UUID jobId;

    // OCR o AI
    private String stage;

    // Datos de OCR
    private UUID batchId;
    private Integer batchNumber;
    private UUID executionId;
    private Integer attemptNumber;
    private String workerId;

    // Datos de IA
    private String modelName;
    private Integer attemptCount;

    private String status;
    private String errorMessage;

    private String beginDate;
    private String endDate;
}

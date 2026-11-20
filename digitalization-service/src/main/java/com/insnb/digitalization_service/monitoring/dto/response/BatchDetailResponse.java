package com.insnb.digitalization_service.monitoring.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchDetailResponse {

    private UUID id;
    private Integer numberBatch;
    private Integer initialPage;
    private Integer finalPage;
    private Integer countPage;

    private String status;
    private String creationDate;
    private String beginDate;
    private String endDate;

    private List<ExecutionDetailResponse> executions;
}
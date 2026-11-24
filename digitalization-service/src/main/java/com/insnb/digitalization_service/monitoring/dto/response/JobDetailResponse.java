package com.insnb.digitalization_service.monitoring.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobDetailResponse {

    private UUID id;
    private String source;
    private String status;

    private Integer pagesToProcess;
    private Integer pagesByBatch;
    private Short priority;

    private String requestDate;
    private String beginDate;
    private String endDate;

    private String aiStatus;
    private BigDecimal aiConfidence;

    private List<BatchDetailResponse> batches;
}

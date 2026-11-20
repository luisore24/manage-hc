package com.insnb.digitalization_service.monitoring.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionDetailResponse {

    private UUID id;
    private Integer tryNumber;
    private String requestIdExtern;
    private String status;
    private String workerId;

    private String beginDate;
    private String endDate;
    private Long durationMs;

    private String errorMessage;
}

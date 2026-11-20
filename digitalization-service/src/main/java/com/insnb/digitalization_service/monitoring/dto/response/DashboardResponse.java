package com.insnb.digitalization_service.monitoring.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {

    private Long totalDocuments;

    private StatusSummaryResponse jobs;

    private StatusSummaryResponse batches;

    private StatusSummaryResponse executions;

    private StatusSummaryResponse aiProcesses;

}
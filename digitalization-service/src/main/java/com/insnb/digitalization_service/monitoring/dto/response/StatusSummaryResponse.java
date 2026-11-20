package com.insnb.digitalization_service.monitoring.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatusSummaryResponse {

    private Long pending;

    private Long processing;

    private Long completed;

    private Long failed;

}
package com.insnb.digitalization_service.collector.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchMessageDTO {

    private UUID batchId;

}

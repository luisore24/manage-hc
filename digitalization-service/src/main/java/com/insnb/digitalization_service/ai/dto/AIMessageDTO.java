package com.insnb.digitalization_service.ai.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIMessageDTO {

    private UUID jobId;

}

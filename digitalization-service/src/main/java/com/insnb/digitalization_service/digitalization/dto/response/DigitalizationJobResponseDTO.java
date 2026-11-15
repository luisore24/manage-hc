package com.insnb.digitalization_service.digitalization.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class DigitalizationJobResponseDTO {

    private UUID jobId;

    private String status;

    private String message;
}
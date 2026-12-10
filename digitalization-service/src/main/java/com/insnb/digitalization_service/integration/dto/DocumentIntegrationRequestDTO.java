package com.insnb.digitalization_service.integration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentIntegrationRequestDTO {

    private UUID documentId;

    private UUID jobId;

    private String originalFileName;

    private String processedFileName;

    private String hashSha256;

    private List<ExtractedFieldIntegrationDTO> extractedFields;
}
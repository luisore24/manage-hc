package com.insnb.digitalization_service.integration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentIntegrationResponseDTO {

    private UUID documentId;

    private String status;

    private UUID patientId;

    private UUID historiaClinicaId;

    private String numeroHistoria;

    private String message;
}

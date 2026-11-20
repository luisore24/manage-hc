package com.insnb.digitalization_service.ai.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientDataExtractionDTO {

    private ExtractedFieldDTO nombres;

    private ExtractedFieldDTO apellidos;

    private ExtractedFieldDTO anioNacimiento;

    private ExtractedFieldDTO numeroDocumento;

    private ExtractedFieldDTO numeroHistoriaClinica;

}

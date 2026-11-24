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

    // Puede venir vacío si el documento contiene fecha completa
    private ExtractedFieldDTO anioNacimiento;

    // Fecha explícita encontrada en el documento: yyyy-MM-dd
    private ExtractedFieldDTO fechaNacimiento;

    // Edad encontrada en el documento: por ejemplo 00.05.08
    private ExtractedFieldDTO edad;

    // Fecha a la que corresponde la edad: yyyy-MM-dd
    private ExtractedFieldDTO fechaReferenciaEdad;

    // DNI, CE u otro tipo de documento
    private ExtractedFieldDTO tipoDocumento;

    private ExtractedFieldDTO numeroDocumento;

    // Número HC encontrado en el documento
    private ExtractedFieldDTO numeroHistoriaClinica;

}

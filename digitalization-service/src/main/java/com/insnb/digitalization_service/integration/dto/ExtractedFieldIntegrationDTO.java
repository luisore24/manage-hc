package com.insnb.digitalization_service.integration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtractedFieldIntegrationDTO {

    private String fieldName;

    private String value;

    private Double confidence;

    private Integer pageNumber;
}

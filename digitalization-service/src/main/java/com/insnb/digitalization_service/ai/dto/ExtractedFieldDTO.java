package com.insnb.digitalization_service.ai.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtractedFieldDTO {

    private String value;

    private Double confidence;
}
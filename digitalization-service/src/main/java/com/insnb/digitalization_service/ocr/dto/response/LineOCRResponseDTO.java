package com.insnb.digitalization_service.ocr.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LineOCRResponseDTO {

    private Integer lineNumber;

    private String text;

    private BigDecimal confidence;

    private List<BigDecimal> coordinates;

}

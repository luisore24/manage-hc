package com.insnb.digitalization_service.ocr.dto.response;


import lombok.*;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageOCRResponseDTO {


    private Integer pageNumber;

    private String status;

    private List<LineOCRResponseDTO> lines;

    private String error;


}

package com.insnb.digitalization_service.ocr.dto.request;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageOCRRequestDTO {

    private Integer pageNumber;

    private String filePartName;

}

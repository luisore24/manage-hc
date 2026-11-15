package com.insnb.digitalization_service.ocr.dto.request;

import lombok.*;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchOCRRequestDTO {

    private String requestId;

    private String documentId;

    private String batchId;

    private List<PageOCRRequestDTO> pages;

}

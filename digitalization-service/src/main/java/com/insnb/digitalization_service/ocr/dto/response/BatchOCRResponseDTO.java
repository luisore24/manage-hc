package com.insnb.digitalization_service.ocr.dto.response;

import lombok.*;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchOCRResponseDTO {

    private String requestId;

    private String documentId;

    private String batchId;

    private String status;

    private Integer totalPages;

    private Integer processedPages;

    private Integer failedPages;

    private List<PageOCRResponseDTO> pages;

    private String engine;

    private String engineVersion;

}

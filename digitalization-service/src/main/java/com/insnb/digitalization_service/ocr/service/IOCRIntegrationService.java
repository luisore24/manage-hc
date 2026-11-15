package com.insnb.digitalization_service.ocr.service;

import java.util.UUID;

public interface IOCRIntegrationService {

    void processBatch(UUID batchId);

}

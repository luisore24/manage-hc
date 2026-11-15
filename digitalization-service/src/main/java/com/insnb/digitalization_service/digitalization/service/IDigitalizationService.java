package com.insnb.digitalization_service.digitalization.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.UUID;

public interface IDigitalizationService {

    UUID createDigitalizationJob(
            MultipartFile file,
            Integer pagesToProcess,
            Integer pagesByBatch,
            BigDecimal rangeConfidence,
            Short priority,
            UUID requestUser
    ) throws IOException;

}
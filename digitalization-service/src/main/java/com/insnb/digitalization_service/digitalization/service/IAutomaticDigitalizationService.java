package com.insnb.digitalization_service.digitalization.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;

public interface IAutomaticDigitalizationService {

    UUID createAutomaticDigitalizationJob(Path filePath)
            throws IOException;

}

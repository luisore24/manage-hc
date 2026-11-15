package com.insnb.digitalization_service.digitalization.storage.service;

import java.io.IOException;
import java.nio.file.Path;

public interface IFileHashService {

    String calculateSha256(Path filePath) throws IOException;

}

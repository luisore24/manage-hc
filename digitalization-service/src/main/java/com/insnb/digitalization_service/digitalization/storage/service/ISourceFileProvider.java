package com.insnb.digitalization_service.digitalization.storage.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface ISourceFileProvider {

    List<Path> findAvailableFiles() throws IOException;

}

package com.insnb.digitalization_service.digitalization.storage.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

public interface IFileStorageService {

    Path storeOriginalFile(MultipartFile file) throws IOException;

}

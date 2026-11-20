package com.insnb.digitalization_service.ocr.client;

import com.insnb.digitalization_service.ocr.dto.request.BatchOCRRequestDTO;
import com.insnb.digitalization_service.ocr.dto.request.PageOCRRequestDTO;
import com.insnb.digitalization_service.ocr.dto.response.BatchOCRResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

@Component
public class PythonOCRClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public PythonOCRClient(
            @Qualifier("ocrRestClient") RestClient restClient,
            ObjectMapper objectMapper
    ) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    public BatchOCRResponseDTO processBatch(
            BatchOCRRequestDTO request,
            Map<String, Path> imagesByPartName) {

        validateRequest(request, imagesByPartName);

        MultiValueMap<String, Object> multipart =
                new LinkedMultiValueMap<>();

        // 1. Agregar metadatos JSON.

        try {

            String metadataJson =
                    objectMapper.writeValueAsString(request);

            HttpHeaders metadataHeaders = new HttpHeaders();

            metadataHeaders.setContentType(
                    MediaType.APPLICATION_JSON
            );

            multipart.add(
                    "metadata",
                    new HttpEntity<>(
                            metadataJson,
                            metadataHeaders
                    )
            );

        } catch (JacksonException  ex) {

            throw new IllegalStateException(
                    "No fue posible serializar los metadatos OCR.",
                    ex
            );
        }

        // 2. Agregar imágenes del lote.

        for (PageOCRRequestDTO page : request.getPages()) {

            Path imagePath = imagesByPartName.get(
                    page.getFilePartName()
            );

            Resource imageResource =
                    new FileSystemResource(imagePath);

            HttpHeaders imageHeaders = new HttpHeaders();

            imageHeaders.setContentType(
                    resolveImageMediaType(imagePath)
            );

            multipart.add(
                    page.getFilePartName(),
                    new HttpEntity<>(
                            imageResource,
                            imageHeaders
                    )
            );
        }

        // 3. Enviar solicitud a Python.

        BatchOCRResponseDTO response = restClient.post()
                .uri("/api/v1/ocr/batches")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(multipart)
                .retrieve()
                .body(BatchOCRResponseDTO.class);

        // 4. Validar respuesta.

        if (response == null) {

            throw new IllegalStateException(
                    "El servicio Python devolvió una respuesta vacía."
            );
        }

        validateResponse(request, response);

        return response;
    }

    private void validateRequest(
            BatchOCRRequestDTO request,
            Map<String, Path> imagesByPartName) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "La solicitud OCR no puede ser nula."
            );
        }

        if (request.getPages() == null
                || request.getPages().isEmpty()) {

            throw new IllegalArgumentException(
                    "El lote debe contener al menos una página."
            );
        }

        if (imagesByPartName == null) {
            throw new IllegalArgumentException(
                    "No se proporcionaron las imágenes del lote."
            );
        }

        for (PageOCRRequestDTO page : request.getPages()) {

            Path imagePath = imagesByPartName.get(
                    page.getFilePartName()
            );

            if (imagePath == null
                    || !Files.isRegularFile(imagePath)) {

                throw new IllegalArgumentException(
                        "No se encontró la imagen correspondiente a la página "
                                + page.getPageNumber()
                );
            }
        }
    }

    private MediaType resolveImageMediaType(Path imagePath) {

        String filename = imagePath.getFileName()
                .toString()
                .toLowerCase();

        if (filename.endsWith(".jpg")
                || filename.endsWith(".jpeg")) {

            return MediaType.IMAGE_JPEG;
        }

        if (filename.endsWith(".png")) {

            return MediaType.IMAGE_PNG;
        }

        throw new IllegalArgumentException(
                "Formato de imagen no permitido: " + filename
        );
    }

    private void validateResponse(
            BatchOCRRequestDTO request,
            BatchOCRResponseDTO response) {

        boolean validIdentifiers =
                Objects.equals(
                        request.getRequestId(),
                        response.getRequestId()
                )
                        && Objects.equals(
                        request.getDocumentId(),
                        response.getDocumentId()
                )
                        && Objects.equals(
                        request.getBatchId(),
                        response.getBatchId()
                );

        if (!validIdentifiers) {

            throw new IllegalStateException(
                    "La respuesta OCR no corresponde a la solicitud enviada."
            );
        }
    }

}

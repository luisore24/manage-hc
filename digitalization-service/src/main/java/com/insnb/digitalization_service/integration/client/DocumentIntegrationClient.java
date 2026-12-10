package com.insnb.digitalization_service.integration.client;

import com.insnb.digitalization_service.integration.dto.DocumentIntegrationRequestDTO;
import com.insnb.digitalization_service.integration.dto.DocumentIntegrationResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
@Slf4j
public class DocumentIntegrationClient {

    private final RestClient restClient;

    public DocumentIntegrationClient(
            @Qualifier("integrationRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public DocumentIntegrationResponseDTO integrateDocument(
            DocumentIntegrationRequestDTO request) {

        try {

            return restClient.post()
                    .uri("/api/v1/integracion/documentos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(DocumentIntegrationResponseDTO.class);

        } catch (RestClientResponseException e) {

            log.error(
                    "Stage 2 integration HTTP error. DocumentId: {}, Status: {}, Response: {}",
                    request.getDocumentId(),
                    e.getStatusCode(),
                    e.getResponseBodyAsString()
            );

            throw e;
        }
    }
}

package com.insnb.digitalization_service.ai.client;

import com.insnb.digitalization_service.ai.dto.RequestOllamaDTO;
import com.insnb.digitalization_service.ai.dto.ResponseOllamaDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;

@Component
public class ClientAIOllama {

    private final RestClient restClient;

    @Value("${ai.ollama.model.name}")
    private String modelName;

    @Value("${ai.ollama.model.temperature}")
    private double temperature;

    @Value("${ai.ollama.model.num-ctx}")
    private int numCtx;

    @Value("${ai.ollama.model.num-predict}")
    private int numPredict;

    @Value("${ai.ollama.model.keep-alive:30m}")
    private String keepAlive;

    @Value("${ai.ollama.model.think:false}")
    private boolean think;

    public ClientAIOllama(
            @Qualifier("aiRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public ResponseOllamaDTO generate(RequestOllamaDTO request) {

        request.setModel(modelName);

        Map<String, Object> options = new HashMap<>();
        options.put("temperature", temperature);
        options.put("num_ctx", numCtx);
        options.put("num_predict", numPredict);

        request.setOptions(options);
        request.setStream(false);
        request.setFormat("json");
        request.setThink(think);
        request.setKeepAlive(keepAlive);

        return restClient.post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ResponseOllamaDTO.class);
    }
}
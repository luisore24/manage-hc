package com.insnb.digitalization_service.ai.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class ClientAIConfig {

    @Value("${ai.ollama.base-url}")
    private String baseUrl;

    @Value("${ai.ollama.connect-timeout}")
    private Duration connectTimeout;

    @Value("${ai.ollama.read-timeout}")
    private Duration readTimeout;

    @Value("${ai.ollama.model.name}")
    private String modelName;

    @Value("${ai.ollama.model.temperature}")
    private double temperature;

    @Value("${ai.ollama.model.num-ctx}")
    private int numCtx;

    @Value("${ai.ollama.model.num-predict}")
    private int numPredict;

    @Bean("aiRestClient")
    public RestClient aiRestClient() {

        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
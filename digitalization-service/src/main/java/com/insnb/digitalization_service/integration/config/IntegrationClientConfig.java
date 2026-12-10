package com.insnb.digitalization_service.integration.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class IntegrationClientConfig {

    @Value("${integration.etapa2.base-url}")
    private String baseUrl;

    @Value("${integration.etapa2.connect-timeout}")
    private Duration connectTimeout;

    @Value("${integration.etapa2.read-timeout}")
    private Duration readTimeout;

    @Bean("integrationRestClient")
    public RestClient integrationRestClient() {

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

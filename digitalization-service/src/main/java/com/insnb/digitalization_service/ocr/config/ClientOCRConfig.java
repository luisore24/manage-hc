package com.insnb.digitalization_service.ocr.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class ClientOCRConfig {

    @Value("${ocr.python.base-url}")
    private String baseUrl;

    @Value("${ocr.python.connect-timeout}")
    private Duration connectTimeout;

    @Value("${ocr.python.read-timeout}")
    private Duration readTimeout;

    @Bean("ocrRestClient")
    public RestClient ocrRestClient() {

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

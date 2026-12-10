package com.insnb.digitalization_service.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestOllamaDTO {

    private String model;

    private String prompt;

    private String format;

    private boolean stream = false;

    private Boolean think;

    @JsonProperty("keep_alive")
    private String keepAlive;

    private Map<String, Object> options;

}

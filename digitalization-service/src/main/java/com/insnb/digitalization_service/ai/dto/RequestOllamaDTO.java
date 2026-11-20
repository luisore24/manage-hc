package com.insnb.digitalization_service.ai.dto;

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

    private Map<String, Object> options;

}

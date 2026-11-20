package com.insnb.digitalization_service.ai.service.impl;

import com.insnb.digitalization_service.ai.dto.PatientDataExtractionDTO;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class AIResponseParser {

    private final ObjectMapper objectMapper;

    public PatientDataExtractionDTO parse(String response) {

        try {
            return objectMapper.readValue(
                    response,
                    PatientDataExtractionDTO.class
            );

        } catch (JacksonException exception) {

            throw new IllegalArgumentException(
                    "Unable to parse AI response as valid JSON",
                    exception
            );
        }
    }
}
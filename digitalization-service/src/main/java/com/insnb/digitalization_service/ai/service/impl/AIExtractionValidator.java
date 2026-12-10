package com.insnb.digitalization_service.ai.service.impl;

import com.insnb.digitalization_service.ai.dto.ExtractedFieldDTO;
import com.insnb.digitalization_service.ai.dto.PatientDataExtractionDTO;

import org.springframework.stereotype.Component;

@Component
public class AIExtractionValidator {

    public void validate(PatientDataExtractionDTO data) {

        if (data == null) {
            throw new IllegalArgumentException(
                    "AI extraction result cannot be null"
            );
        }

        boolean hasData =
                hasValue(data.getNombres())
                        || hasValue(data.getApellidos())
                        || hasValue(data.getAnioNacimiento())
                        || hasValue(data.getNumeroDocumento())
                        || hasValue(data.getNumeroHistoriaClinica());

        if (!hasData) {
            throw new IllegalArgumentException(
                    "AI extraction did not identify any patient data"
            );
        }

        validateBirthYear(data.getAnioNacimiento());

        validateConfidence(data.getNombres());
        validateConfidence(data.getApellidos());
        validateConfidence(data.getAnioNacimiento());
        validateConfidence(data.getNumeroDocumento());
        validateConfidence(data.getNumeroHistoriaClinica());
    }

    private boolean hasValue(ExtractedFieldDTO field) {
        return field != null
                && field.getValue() != null
                && !field.getValue().isBlank();
    }

    private void validateBirthYear(ExtractedFieldDTO field) {

        if (!hasValue(field)) {
            return;
        }

        try {
            int year = Integer.parseInt(field.getValue());

            if (year < 1900 || year > 2100) {
                throw new IllegalArgumentException(
                        "Extracted birth year is outside the accepted range"
                );
            }

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Extracted birth year must be a valid integer",
                    exception
            );
        }
    }

    private void validateConfidence(ExtractedFieldDTO field) {

        if (field == null) {
            return;
        }

        Double confidence = field.getConfidence();

        if (confidence == null) {
            if (hasValue(field)) {
                throw new IllegalArgumentException(
                        "Confidence is required when a field has a value"
                );
            }
            return;
        }

        if (confidence < 0.0 || confidence > 1.0) {
            throw new IllegalArgumentException(
                    "Confidence must be between 0.0 and 1.0"
            );
        }
    }
}
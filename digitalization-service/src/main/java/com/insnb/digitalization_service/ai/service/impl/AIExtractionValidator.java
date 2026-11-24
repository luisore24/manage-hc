package com.insnb.digitalization_service.ai.service.impl;

import com.insnb.digitalization_service.ai.dto.ExtractedFieldDTO;
import com.insnb.digitalization_service.ai.dto.PatientDataExtractionDTO;

import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class AIExtractionValidator {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ISO_LOCAL_DATE;

    private static final Pattern AGE_PATTERN =
            Pattern.compile("^\\d{2,3}\\.\\d{2}\\.\\d{2}$");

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
                        || hasValue(data.getFechaNacimiento())
                        || hasValue(data.getEdad())
                        || hasValue(data.getFechaReferenciaEdad())
                        || hasValue(data.getTipoDocumento())
                        || hasValue(data.getNumeroDocumento())
                        || hasValue(data.getNumeroHistoriaClinica());

        if (!hasData) {
            throw new IllegalArgumentException(
                    "AI extraction did not identify any patient data"
            );
        }

        validateBirthYear(data.getAnioNacimiento());
        validateDate(data.getFechaNacimiento(), "birth date");
        validateDate(data.getFechaReferenciaEdad(), "age reference date");
        validateAge(data.getEdad());

        validateConfidence(data.getNombres());
        validateConfidence(data.getApellidos());
        validateConfidence(data.getAnioNacimiento());
        validateConfidence(data.getFechaNacimiento());
        validateConfidence(data.getEdad());
        validateConfidence(data.getFechaReferenciaEdad());
        validateConfidence(data.getTipoDocumento());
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

    private void validateDate(
            ExtractedFieldDTO field,
            String fieldName
    ) {

        if (!hasValue(field)) {
            return;
        }

        try {
            LocalDate.parse(field.getValue(), DATE_FORMATTER);

        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(
                    "Extracted " + fieldName + " must use yyyy-MM-dd format",
                    exception
            );
        }
    }

    private void validateAge(ExtractedFieldDTO field) {

        if (!hasValue(field)) {
            return;
        }

        Matcher matcher = AGE_PATTERN.matcher(field.getValue());

        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "Extracted age must use years.months.days format"
            );
        }

        String[] parts = field.getValue().split("\\.");

        int months = Integer.parseInt(parts[1]);
        int days = Integer.parseInt(parts[2]);

        if (months > 11 || days > 31) {
            throw new IllegalArgumentException(
                    "Extracted age contains invalid months or days"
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

        if (!Double.isFinite(confidence)
                || confidence < 0.0
                || confidence > 1.0) {

            throw new IllegalArgumentException(
                    "Confidence must be between 0.0 and 1.0"
            );
        }
    }
}
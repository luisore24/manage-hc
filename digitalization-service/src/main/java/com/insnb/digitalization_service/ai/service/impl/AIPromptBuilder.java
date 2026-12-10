package com.insnb.digitalization_service.ai.service.impl;

import org.springframework.stereotype.Component;

@Component
public class AIPromptBuilder {

    public String buildPatientDataExtractionPrompt(String ocrText) {
        return """
            Eres un asistente especializado en extracción de datos
            de documentos clínicos digitalizados.

            Tu tarea es identificar los siguientes datos del paciente
            utilizando exclusivamente el texto OCR proporcionado:

            1. nombres
            2. apellidos
            3. anioNacimiento
            4. numeroDocumento
            5. numeroHistoriaClinica

            REGLAS OBLIGATORIAS:

            - No inventes información.
            - No completes datos mediante suposiciones.
            - Si un dato no aparece o no puede identificarse,
              devuelve null en value y null en confidence.
            - Respeta los valores encontrados en el documento.
            - No confundas el número de documento con el número
              de historia clínica.
            - El año de nacimiento debe expresarse como una cadena
              numérica de cuatro dígitos.
            - La confianza debe ser un número entre 0.0 y 1.0.
            - La confianza representa tu estimación de certeza
              sobre la extracción del campo.
            - No confundas la confianza de extracción con la
              confianza del OCR.
            - Devuelve exclusivamente un objeto JSON válido.
            - No incluyas explicaciones, comentarios ni Markdown.

            FORMATO DE RESPUESTA:

            {
              "nombres": {
                "value": null,
                "confidence": null
              },
              "apellidos": {
                "value": null,
                "confidence": null
              },
              "anioNacimiento": {
                "value": null,
                "confidence": null
              },
              "numeroDocumento": {
                "value": null,
                "confidence": null
              },
              "numeroHistoriaClinica": {
                "value": null,
                "confidence": null
              }
            }

            TEXTO OCR DEL DOCUMENTO:

            %s
            """.formatted(ocrText);
    }
}
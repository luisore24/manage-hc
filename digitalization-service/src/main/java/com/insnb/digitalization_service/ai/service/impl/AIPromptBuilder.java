package com.insnb.digitalization_service.ai.service.impl;

import org.springframework.stereotype.Component;

@Component
public class AIPromptBuilder {

    public String buildPatientDataExtractionPrompt(String ocrText) {
        return """
            Eres un asistente especializado en extracción de datos de pacientes de documentos clínicos.

            Analiza exclusivamente el texto OCR proporcionado y extrae los siguientes campos:
            1.-nombres
            2.-apellidos
            3.-anioNacimiento
            4.-fechaNacimiento
            5.-edad
            6.-fechaReferenciaEdad
            7.-tipoDocumento
            8.-numeroDocumento
            9.-numeroHistoriaClinica

            REGLAS DE EXTRACCIÓN:
            No inventes, completes ni deduzcas información.
            Si un campo no aparece o no puede identificarse, devuelve value: null y confidence: null.
            Conserva los valores originales, excepto los formatos de fecha solicitados.
            La confianza debe estar entre 0.0 y 1.0 y representar la certeza de identificación del dato, no la confianza OCR.
            
            NOMBRES Y APELLIDOS:
            Extrae ambos campos por separado cuando sea posible identificarlos.
            No inventes la separación de apellidos.

            FECHAS Y EDAD:
            anioNacimiento: cuatro dígitos. Puedes obtenerlo de una fecha de nacimiento explícita.
            fechaNacimiento: solo si aparece explícitamente. Formato yyyy-MM-dd.
            No confundas fechas de nacimiento con fechas de atención, apertura, impresión o registro.
            edad: conserva exactamente el valor encontrado. El formato 00.05.08 representa años, meses y días.
            fechaReferenciaEdad: solo extrae una fecha explícitamente asociada a la edad. Formato yyyy-MM-dd. No asumas que corresponde a la fecha de impresión.

            DOCUMENTO DE IDENTIDAD:
            tipoDocumento: identifica DNI, CE u otro tipo únicamente cuando esté indicado explícitamente.
            numeroDocumento: conserva exactamente el número encontrado.
            Si está asociado a DNI y tiene una longitud distinta de 8 dígitos, conserva el valor y asigna una confianza inferior a 0.7.
            No deduzcas el tipo de documento por su longitud.

            HISTORIA CLÍNICA:
            Identifica el número asociado a las etiquetas HC, H.C., HCL, Historia Clínica o N° Historia Clínica.
            El número puede aparecer a la derecha, debajo o cerca de la etiqueta.
            Si existe una asociación clara entre la etiqueta HC y un número, extráelo.
            No confundas el número con DNI, atención, FATI, solicitud o expediente.
            Conserva exactamente los caracteres encontrados. No agregues, elimines ni sustituyas dígitos.
            Si la asociación no es suficientemente clara, devuelve null en ambos atributos.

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
              "fechaNacimiento": {
                "value": null,
                "confidence": null
              },
              "edad": {
                "value": null,
                "confidence": null
              },
              "fechaReferenciaEdad": {
                "value": null,
                "confidence": null
              },
              "tipoDocumento": {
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
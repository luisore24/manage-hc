package com.insnb.digitalization_service.ai.service.impl;

import org.springframework.stereotype.Component;

@Component
public class AIPromptBuilder {

    public String buildPatientDataExtractionPrompt(String ocrText) {
        return """
            Eres un asistente especializado en extracción de datos
            de documentos clínicos digitalizados.

            Tu tarea es identificar los datos del paciente utilizando
            exclusivamente el texto OCR proporcionado.

            CAMPOS QUE DEBES EXTRAER:

            1. nombres
            2. apellidos
            3. anioNacimiento
            4. fechaNacimiento
            5. edad
            6. fechaReferenciaEdad
            7. tipoDocumento
            8. numeroDocumento
            9. numeroHistoriaClinica

            REGLAS GENERALES:

            - No inventes información.
            - No completes datos mediante suposiciones.
            - Si un dato no aparece o no puede identificarse,
              devuelve null en value y null en confidence.
            - Respeta los valores encontrados en el documento.
            - No confundas el número de documento con el número
              de historia clínica.
            - No confundas el número de historia clínica con
              números de atención, solicitud o expediente.
            - La confianza debe ser un número entre 0.0 y 1.0.
            - La confianza representa tu estimación de certeza
              sobre la extracción del campo.
            - No confundas la confianza de extracción con
              la confianza del OCR.
            - Devuelve exclusivamente un objeto JSON válido.
            - No incluyas explicaciones ni Markdown.

            REGLAS PARA NOMBRES Y APELLIDOS:

            - Extrae nombres y apellidos por separado cuando
              el documento permita identificarlos.
            - No inventes la separación de apellidos.
            - Si no puedes identificar un campo, devuelve null.

            REGLAS PARA FECHAS:

            - anioNacimiento debe contener cuatro dígitos.
            - fechaNacimiento debe contener una fecha explícita
              de nacimiento encontrada en el documento.
            - fechaNacimiento debe expresarse como yyyy-MM-dd.
            - No calcules ni deduzcas fechaNacimiento.
            - Si encuentras fechaNacimiento, puedes extraer
              también anioNacimiento de esa misma fecha.
            - No confundas fecha de atención, apertura,
              impresión o registro con fecha de nacimiento.

            REGLAS PARA EDAD:

            - Extrae la edad exactamente como aparece.
            - Una edad como 00.05.08 representa años, meses
              y días, respectivamente.
            - No interpretes ese valor como una fecha.
            - fechaReferenciaEdad debe corresponder a la fecha
              a la que se refiere explícitamente la edad.
            - No asumas que la fecha de impresión es la referencia.
            - Si no puedes determinar la fecha de referencia,
              devuelve null.
            - fechaReferenciaEdad debe expresarse como yyyy-MM-dd.

            REGLAS PARA DOCUMENTO DE IDENTIDAD:

            - tipoDocumento debe identificar DNI, CE, Número de documento u otro
              tipo cuando aparezca explícitamente.
            - No deduzcas el tipo de documento únicamente
              por la cantidad de dígitos.
            - numeroDocumento debe conservar el número encontrado.
            - Si el número está cerca a una etiqueta DNI, considerar que debe tener 8 caracteres,
            si tiene más dígitos o menos de 8  devolver el valor, pero en confidence considera un valor por debajo de 0.7

            REGLAS PARA HISTORIA CLINICA:

            - Identifica el número de Historia Clínica utilizando
                las etiquetas, abreviaturas y referencias presentes
                en el documento.

            - Considera que las etiquetas "HC", "H.C.", "HCL",
                "Historia Clínica" y "N° Historia Clínica" pueden
                 identificar el número de Historia Clínica.

            - Cuando encuentres una etiqueta como "HC", considera
                como posible número de Historia Clínica el número
                que aparece inmediatamente a su derecha, debajo
                o próximo a ella.

            - Si encuentras una etiqueta "HC" seguida de un número,
                extrae ese número como numeroHistoriaClinica,
                siempre que no exista evidencia de que corresponde
                a otro identificador.

            - No confundas este número con números de atención,
              FATI, solicitud, expediente o documento de identidad.

            - Conserva exactamente los dígitos identificados.
            No agregues, elimines ni sustituyas caracteres.

            - Si no puedes identificar con suficiente certeza
            el número asociado a la Historia Clínica,
            devuelve null en value y null en confidence.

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
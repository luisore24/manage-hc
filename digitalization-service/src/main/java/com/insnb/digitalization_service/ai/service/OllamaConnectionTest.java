package com.insnb.digitalization_service.ai.service;

import com.insnb.digitalization_service.ai.client.ClientAIOllama;
import com.insnb.digitalization_service.ai.dto.RequestOllamaDTO;
import com.insnb.digitalization_service.ai.dto.ResponseOllamaDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

//@Component
@RequiredArgsConstructor
@Slf4j
public class OllamaConnectionTest implements CommandLineRunner {

    private final ClientAIOllama clientAIOllama;

    @Override
    public void run(String... args) {

        log.info("========== INICIO DE OLLAMA ==========");

        try {

            RequestOllamaDTO request = RequestOllamaDTO.builder()
                    .model("qwen3:4b-instruct-2507-q4_K_M")
                    .prompt("Responde en español: ¿Qué es una historia clínica?")
                    .stream(false)
                    .options(Map.of(
                            "temperature", 0.1,
                            "num_ctx", 4096,
                            "num_predict", 200
                    ))
                    .build();

            log.info("Enviando solicitud a Ollama...");

            ResponseOllamaDTO response = clientAIOllama.generate(request);

            log.info("Respuesta recibida de Ollama.");
            log.info("Modelo: {}", response.getModel());
            log.info("Contenido: {}", response.getResponse());
            log.info("Finalizado: {}", response.isDone());

        } catch (Exception ex) {

            log.error("Error durante la comunicación con Ollama", ex);
        }

        log.info("========== FIN DE OLLAMA ==========");
    }
}

package com.insnb.digitalization_service.collector.producer;


import com.insnb.digitalization_service.collector.config.RabbitMQConfig;
import com.insnb.digitalization_service.collector.dto.BatchMessageDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BatchMessageProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public void publishBatch(UUID batchId) {

        if (batchId == null) {
            throw new IllegalArgumentException(
                    "Batch ID cannot be null"
            );
        }

        BatchMessageDTO message = BatchMessageDTO.builder()
                .batchId(batchId)
                .build();

        String messageJson = objectMapper.writeValueAsString(message);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.BATCH_EXCHANGE,
                RabbitMQConfig.BATCH_ROUTING_KEY,
                messageJson
        );
    }

}

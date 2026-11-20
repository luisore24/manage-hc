package com.insnb.digitalization_service.collector.producer;


import com.insnb.digitalization_service.collector.config.RabbitMQConfig;
import com.insnb.digitalization_service.collector.dto.BatchMessageDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class BatchMessageProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public void publishBatch(UUID batchId) {

        if (batchId == null) {
            throw new IllegalArgumentException(
                    "Batch ID cannot be null"
            );
        }

        try {

            BatchMessageDTO message = BatchMessageDTO.builder()
                    .batchId(batchId)
                    .build();

            String messageJson = objectMapper.writeValueAsString(message);

            CorrelationData correlationData =
                    new CorrelationData(batchId.toString());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.BATCH_EXCHANGE,
                    RabbitMQConfig.BATCH_ROUTING_KEY,
                    messageJson,
                    correlationData
            );

            log.info(
                    "Batch message published. Batch ID: {}",
                    batchId
            );

            CorrelationData.Confirm confirm =
                    correlationData.getFuture().get(10, TimeUnit.SECONDS);

            if (!confirm.ack()) {
                throw new IllegalStateException(
                        "RabbitMQ rejected batch message: " + confirm.reason()
                );
            }

            if (correlationData.getReturned() != null) {
                throw new IllegalStateException(
                        "Batch message could not be routed to a queue"
                );
            }

        } catch (Exception exception) {

            log.error(
                    "Error publishing batch message. Batch ID: {}",
                    batchId,
                    exception
            );

            throw new IllegalStateException(
                    "Could not publish batch message: " + batchId,
                    exception
            );
        }
    }
}
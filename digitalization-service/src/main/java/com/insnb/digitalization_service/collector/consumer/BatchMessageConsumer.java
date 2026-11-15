package com.insnb.digitalization_service.collector.consumer;

import com.insnb.digitalization_service.collector.config.RabbitMQConfig;
import com.insnb.digitalization_service.collector.dto.BatchMessageDTO;
import com.insnb.digitalization_service.ocr.service.IOCRIntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class BatchMessageConsumer {

    private final IOCRIntegrationService ocrIntegrationService;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues = RabbitMQConfig.BATCH_QUEUE)
    public void receiveBatch(String messageJson) {

        BatchMessageDTO message = objectMapper.readValue(
                messageJson,
                BatchMessageDTO.class
        );

        if (message.getBatchId() == null) {

            throw new IllegalArgumentException(
                    "Received message without batch ID"
            );
        }


        ocrIntegrationService.processBatch(message.getBatchId());
    }

//    @RabbitListener(queues = RabbitMQConfig.BATCH_QUEUE)
//    public void receiveBatch(String messageJson) {
//
//        BatchMessageDTO message = objectMapper.readValue(
//                messageJson,
//                BatchMessageDTO.class
//        );
//
//        if (message.getBatchId() == null) {
//            throw new IllegalArgumentException(
//                    "Received message without batch ID"
//            );
//        }
//
//        System.out.println(
//                "RabbitMQ message received. Batch ID: "
//                        + message.getBatchId()
//        );
//    }


}

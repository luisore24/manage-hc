package com.insnb.digitalization_service.ai.messaging;

import com.insnb.digitalization_service.ai.dto.AIMessageDTO;
import com.insnb.digitalization_service.collector.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AIMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public void send(AIMessageDTO message) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.AI_EXCHANGE,
                RabbitMQConfig.AI_ROUTING_KEY,
                message
        );
    }
}
package com.insnb.digitalization_service.collector.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String BATCH_QUEUE =
            "digitalization.batch.queue";

    public static final String BATCH_EXCHANGE =
            "digitalization.batch.exchange";

    public static final String BATCH_ROUTING_KEY =
            "digitalization.batch";

    public static final String BATCH_DLX =
            "digitalization.batch.dlx";

    public static final String BATCH_DLQ =
            "digitalization.batch.dlq";

    public static final String BATCH_DLQ_ROUTING_KEY =
            "digitalization.batch.failed";

    @Bean
    public Queue batchQueue() {
        return QueueBuilder.durable(BATCH_QUEUE)
                .deadLetterExchange(BATCH_DLX)
                .deadLetterRoutingKey(BATCH_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public DirectExchange batchExchange() {
        return new DirectExchange(BATCH_EXCHANGE);
    }

    @Bean
    public Binding batchBinding(
            Queue batchQueue,
            DirectExchange batchExchange) {

        return BindingBuilder
                .bind(batchQueue)
                .to(batchExchange)
                .with(BATCH_ROUTING_KEY);
    }

    @Bean
    public DirectExchange batchDeadLetterExchange() {
        return new DirectExchange(BATCH_DLX);
    }

    @Bean
    public Queue batchDeadLetterQueue() {
        return QueueBuilder.durable(BATCH_DLQ).build();
    }

    @Bean
    public Binding batchDeadLetterBinding(
            Queue batchDeadLetterQueue,
            DirectExchange batchDeadLetterExchange) {

        return BindingBuilder
                .bind(batchDeadLetterQueue)
                .to(batchDeadLetterExchange)
                .with(BATCH_DLQ_ROUTING_KEY);
    }

}

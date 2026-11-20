package com.insnb.digitalization_service.collector.config;


import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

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

    public static final String AI_QUEUE =
            "digitalization.ai.queue";

    public static final String AI_EXCHANGE =
            "digitalization.ai.exchange";

    public static final String AI_ROUTING_KEY =
            "digitalization.ai";

    public static final String AI_DLX =
            "digitalization.ai.dlx";

    public static final String AI_DLQ =
            "digitalization.ai.dlq";

    public static final String AI_DLQ_ROUTING_KEY =
            "digitalization.ai.failed";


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

    @Bean
    public Queue aiQueue() {
        return QueueBuilder.durable(AI_QUEUE)
                .deadLetterExchange(AI_DLX)
                .deadLetterRoutingKey(AI_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public DirectExchange aiExchange() {
        return new DirectExchange(AI_EXCHANGE);
    }

    @Bean
    public Binding aiBinding(
            @Qualifier("aiQueue") Queue aiQueue,
            @Qualifier("aiExchange") DirectExchange aiExchange) {

        return BindingBuilder
                .bind(aiQueue)
                .to(aiExchange)
                .with(AI_ROUTING_KEY);
    }

    @Bean
    public DirectExchange aiDeadLetterExchange() {
        return new DirectExchange(AI_DLX);
    }

    @Bean
    public Queue aiDeadLetterQueue() {
        return QueueBuilder.durable(AI_DLQ).build();
    }

    @Bean
    public Binding aiDeadLetterBinding(
            @Qualifier("aiDeadLetterQueue") Queue aiDeadLetterQueue,
            @Qualifier("aiDeadLetterExchange") DirectExchange aiDeadLetterExchange) {

        return BindingBuilder
                .bind(aiDeadLetterQueue)
                .to(aiDeadLetterExchange)
                .with(AI_DLQ_ROUTING_KEY);
    }

    @Bean
    public JacksonJsonMessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            JacksonJsonMessageConverter messageConverter) {

        RabbitTemplate rabbitTemplate =
                new RabbitTemplate(connectionFactory);

        rabbitTemplate.setMessageConverter(messageConverter);

        return rabbitTemplate;
    }

    @Bean(name = "aiListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory aiListenerContainerFactory(
            ConnectionFactory connectionFactory,
            JacksonJsonMessageConverter messageConverter) {

        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();

        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);

        factory.setConcurrentConsumers(1);
        factory.setMaxConcurrentConsumers(1);
        factory.setPrefetchCount(1);

        factory.setDefaultRequeueRejected(false);

        return factory;
    }


}

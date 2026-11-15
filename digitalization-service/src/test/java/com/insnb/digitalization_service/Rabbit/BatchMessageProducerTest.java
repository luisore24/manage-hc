package com.insnb.digitalization_service.Rabbit;

import com.insnb.digitalization_service.collector.producer.BatchMessageProducer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
class BatchMessageProducerTest {

    @Autowired
    private BatchMessageProducer batchMessageProducer;

    @Test
    void shouldPublishBatchMessage() {

        UUID batchId = UUID.randomUUID();

        batchMessageProducer.publishBatch(batchId);

        System.out.println(
                "Batch message published. ID: " + batchId
        );
    }
}
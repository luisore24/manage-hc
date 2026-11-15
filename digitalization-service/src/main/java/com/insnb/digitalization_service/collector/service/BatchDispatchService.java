package com.insnb.digitalization_service.collector.service;

import com.insnb.digitalization_service.collector.producer.BatchMessageProducer;
import com.insnb.digitalization_service.processing.entity.BatchProcess;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BatchDispatchService {

    private final BatchMessageProducer batchMessageProducer;

    public void dispatchBatches(List<UUID> batchIds) {

        if (batchIds == null || batchIds.isEmpty()) {
            return;
        }

        for (UUID batchId : batchIds) {

            if (batchId == null) {
                continue;
            }

            batchMessageProducer.publishBatch(batchId);
        }
    }

}

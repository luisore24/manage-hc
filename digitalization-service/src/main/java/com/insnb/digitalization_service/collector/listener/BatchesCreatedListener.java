package com.insnb.digitalization_service.collector.listener;

import com.insnb.digitalization_service.collector.event.BatchesCreatedEvent;
import com.insnb.digitalization_service.collector.service.BatchDispatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class BatchesCreatedListener {

    private final BatchDispatchService batchDispatchService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleBatchesCreated(BatchesCreatedEvent event) {

        batchDispatchService.dispatchBatches(
                event.batchIds()
        );
    }
}
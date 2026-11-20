package com.insnb.digitalization_service.processing.event;

import com.insnb.digitalization_service.ai.dto.AIMessageDTO;
import com.insnb.digitalization_service.ai.messaging.AIMessageProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class OCRJobCompletedListener {

    private final AIMessageProducer aiMessageProducer;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOCRJobCompleted(OCRJobCompletedEvent event) {

        AIMessageDTO message = AIMessageDTO.builder()
                .jobId(event.jobId())
                .build();

        aiMessageProducer.send(message);

        log.info(
                "AI message published for completed OCR job: {}",
                event.jobId()
        );
    }
}

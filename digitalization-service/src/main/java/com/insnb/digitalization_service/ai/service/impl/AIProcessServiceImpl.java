package com.insnb.digitalization_service.ai.service.impl;

import com.insnb.digitalization_service.ai.entity.AIProcess;
import com.insnb.digitalization_service.ai.repository.AIProcessRepository;
import com.insnb.digitalization_service.ai.service.IAIProcessService;
import com.insnb.digitalization_service.processing.entity.JobProcess;
import com.insnb.digitalization_service.processing.repository.JobProcessRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.insnb.digitalization_service.ai.event.AIProcessCompletedEvent;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AIProcessServiceImpl implements IAIProcessService {

    private final AIProcessRepository aiProcessRepository;
    private final JobProcessRepository jobProcessRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public AIProcess createProcess(UUID jobId, String modelName) {

        // Evitar crear más de un proceso IA para el mismo trabajo.
        Optional<AIProcess> existingProcess =
                aiProcessRepository.findByJob_Id(jobId);

        if (existingProcess.isPresent()) {
            return existingProcess.get();
        }

        JobProcess job = jobProcessRepository.findById(jobId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Job not found: " + jobId
                ));

        AIProcess process = AIProcess.builder()
                .job(job)
                .status("PENDING")
                .modelName(modelName)
                .attemptCount(0)
                .requestDate(Instant.now())
                .build();

        return aiProcessRepository.save(process);
    }

    @Override
    public Optional<AIProcess> findByJobId(UUID jobId) {

        return aiProcessRepository.findByJob_Id(jobId);
    }

    @Override
    @Transactional
    public AIProcess startProcess(UUID processId) {

        AIProcess process = aiProcessRepository.findByIdForUpdate(processId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "AI process not found: " + processId
                        )
                );

        if ("PROCESSING".equals(process.getStatus())) {
            throw new IllegalStateException(
                    "AI process is already being processed: " + processId
            );
        }

        if ("COMPLETED".equals(process.getStatus())) {
            throw new IllegalStateException(
                    "AI process has already been completed: " + processId
            );
        }

        process.setStatus("PROCESSING");
        process.setAttemptCount(process.getAttemptCount() + 1);
        process.setBeginDate(Instant.now());
        process.setEndDate(null);
        process.setErrorMessage(null);

        return aiProcessRepository.save(process);
    }

    @Override
    @Transactional
    public AIProcess completeProcess(UUID processId) {

        AIProcess process = findProcess(processId);

        if (!"PROCESSING".equals(process.getStatus())) {
            throw new IllegalStateException(
                    "AI process is not in PROCESSING state: " + processId
            );
        }

        process.setStatus("COMPLETED");
        process.setEndDate(Instant.now());

        AIProcess savedProcess = aiProcessRepository.save(process);

        log.info(
                "Publishing AIProcessCompletedEvent. ProcessId: {}",
                savedProcess.getId()
        );

        eventPublisher.publishEvent(
                new AIProcessCompletedEvent(savedProcess.getId())
        );

        return savedProcess;
    }

    @Override
    @Transactional
    public AIProcess failProcess(UUID processId, String errorMessage) {

        AIProcess process = findProcess(processId);

        if (!"PROCESSING".equals(process.getStatus())) {
            throw new IllegalStateException(
                    "AI process is not in PROCESSING state: " + processId
            );
        }

        process.setStatus("FAILED");
        process.setEndDate(Instant.now());
        process.setErrorMessage(errorMessage);

        return aiProcessRepository.save(process);
    }

    private AIProcess findProcess(UUID processId) {

        return aiProcessRepository.findById(processId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "AI process not found: " + processId
                ));
    }
}

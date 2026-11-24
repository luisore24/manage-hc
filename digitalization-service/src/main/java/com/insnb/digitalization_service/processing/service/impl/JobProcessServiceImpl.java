package com.insnb.digitalization_service.processing.service.impl;

import com.insnb.digitalization_service.processing.entity.BatchProcess;
import com.insnb.digitalization_service.processing.entity.JobProcess;
import com.insnb.digitalization_service.processing.event.OCRJobCompletedEvent;
import com.insnb.digitalization_service.processing.repository.BatchProcessRepository;
import com.insnb.digitalization_service.processing.repository.JobProcessRepository;
import com.insnb.digitalization_service.processing.service.IJobProcessService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JobProcessServiceImpl implements IJobProcessService<JobProcess> {

    private final JobProcessRepository jobProcessRepository;
    private final BatchProcessRepository batchProcessRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public Optional<JobProcess> findById(UUID id) {
        return jobProcessRepository.findById(id);
    }

    @Override
    public Page<JobProcess> findByStatus(String status, Pageable pageable) {
        return jobProcessRepository.findByStatus(status, pageable);
    }

    @Override
    public Page<JobProcess> findPendingJobs(Pageable pageable) {
        return jobProcessRepository.findByStatusOrderByPriorityAscRequestDateAsc(
                "PENDING", pageable
        );
    }

    @Override
    public Page<JobProcess> findByDocument(UUID documentId, Pageable pageable) {
        return jobProcessRepository.findByMedicalDocument_IdOrderByRequestDateDesc(
                documentId, pageable
        );
    }

    @Override
    @Transactional
    public JobProcess save(JobProcess jobProcess) {
        return jobProcessRepository.save(jobProcess);
    }

    @Override
    @Transactional
    public void finalizeOCRJob(UUID jobId) {

        // 1. Obtener el trabajo con bloqueo
        JobProcess job = jobProcessRepository.findByIdForUpdate(jobId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Job not found: " + jobId
                ));

        // 2. Verificar si el trabajo ya estaba completado
        boolean wasCompleted = "COMPLETED".equals(job.getStatus());

        // 3. Comprobar si todavía existen lotes activos
        boolean hasActiveBatches =
                batchProcessRepository.existsByJob_IdAndStatusIn(
                        jobId,
                        List.of("PENDING", "PROCESSING")
                );

        if (hasActiveBatches) {
            return;
        }

        // 4. Obtener todos los lotes
        List<BatchProcess> batches =
                batchProcessRepository.findByJob_IdOrderByNumberBactchAsc(jobId);

        if (batches.isEmpty()) {
            throw new IllegalStateException(
                    "The job does not contain any batches: " + jobId
            );
        }

        // 5. Contabilizar resultados
        long completedBatches = batches.stream()
                .filter(batch -> "COMPLETED".equals(batch.getStatus()))
                .count();

        long partialBatches = batches.stream()
                .filter(batch -> "PARTIAL".equals(batch.getStatus()))
                .count();

        long failedBatches = batches.stream()
                .filter(batch -> "FAILED".equals(batch.getStatus()))
                .count();

        // 6. Validar que todos los lotes tengan un estado final
        if (completedBatches + partialBatches + failedBatches != batches.size()) {
            throw new IllegalStateException(
                    "The job contains batches with unexpected statuses: " + jobId
            );
        }

        // 7. Determinar el estado global
        if (completedBatches == batches.size()) {

            job.setStatus("COMPLETED");

        } else if (completedBatches > 0 || partialBatches > 0) {

            job.setStatus("PARTIAL");

        } else {

            job.setStatus("FAILED");
        }

        // 8. Registrar fecha de finalización
        job.setEndDate(Instant.now());

        jobProcessRepository.save(job);

        // 9. Publicar evento únicamente cuando el OCR
        // finaliza completamente por primera vez
        if ("COMPLETED".equals(job.getStatus()) && !wasCompleted) {
            eventPublisher.publishEvent(new OCRJobCompletedEvent(jobId));
        }
    }

    @Override
    @Transactional(
            propagation = Propagation.REQUIRES_NEW,
            readOnly = true
    )
    public Optional<JobProcess> findWithMedicalDocumentById(UUID id) {
        return jobProcessRepository.findWithMedicalDocumentById(id);
    }

}
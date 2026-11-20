package com.insnb.digitalization_service.processing.service.impl;

import com.insnb.digitalization_service.collector.event.BatchesCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.insnb.digitalization_service.processing.entity.BatchProcess;
import com.insnb.digitalization_service.processing.entity.JobProcess;
import com.insnb.digitalization_service.processing.repository.BatchProcessRepository;
import com.insnb.digitalization_service.processing.service.IBatchProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BatchProcessServiceImpl implements IBatchProcessService<BatchProcess> {

    private final BatchProcessRepository batchProcessRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public List<BatchProcess> findByJob(UUID jobId) {
        return batchProcessRepository.findByJob_IdOrderByNumberBactchAsc(jobId);
    }

    @Override
    public List<BatchProcess> findPendingByJob(UUID jobId) {
        return batchProcessRepository.findByJob_IdAndStatus(jobId, "PENDING");
    }

    @Override
    @Transactional
    public List<BatchProcess> createBatches(JobProcess job) {

        if (job == null || job.getId() == null) {
            throw new IllegalArgumentException(
                    "Job must be persisted before creating batches"
            );
        }

        Integer totalPages = job.getPagesToProcess();
        Integer pagesByBatch = job.getPagesByBatch();



        if (totalPages == null || totalPages <= 0) {
            throw new IllegalArgumentException(
                    "The number of pages to process must be greater than zero"
            );
        }

        if (pagesByBatch == null || pagesByBatch <= 0) {
            throw new IllegalArgumentException(
                    "The number of pages per batch must be greater than zero"
            );
        }

        if (batchProcessRepository.existsByJob_IdAndNumberBactch(
                job.getId(), 1
        )) {
            throw new IllegalStateException(
                    "Batches have already been created for this job"
            );
        }

        List<BatchProcess> batches = new java.util.ArrayList<>();

        int batchNumber = 1;

        for (int initialPage = 1;
             initialPage <= totalPages;
             initialPage += pagesByBatch) {

            int finalPage = Math.min(
                    initialPage + pagesByBatch - 1,
                    totalPages
            );

            BatchProcess batch = new BatchProcess();

            batch.setJob(job);
            batch.setNumberBactch(batchNumber++);
            batch.setInitialPage(initialPage);
            batch.setFinalPage(finalPage);
            batch.setCountPage(finalPage - initialPage + 1);
            batch.setStatus("PENDING");
            batch.setCreationDate(Instant.now());

            batches.add(batch);
        }

        List<BatchProcess> savedBatches = batchProcessRepository.saveAll(batches);

        List<UUID> batchIds = savedBatches.stream()
                .map(BatchProcess::getId)
                .toList();

        eventPublisher.publishEvent(
                new BatchesCreatedEvent(batchIds)
        );

        return savedBatches;

        //return batchProcessRepository.saveAll(batches);
    }

    @Override
    @Transactional
    public BatchProcess save(BatchProcess batch) {
        return batchProcessRepository.save(batch);
    }

    @Override
    public Optional<BatchProcess> findById(UUID id) {
        return batchProcessRepository.findById(id);
    }

    @Override
    @Transactional
    public boolean claimBatch(UUID batchId) {

        int updatedRows = batchProcessRepository.claimBatch(
                batchId,
                Instant.now()
        );

        return updatedRows == 1;
    }

}

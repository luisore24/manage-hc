package com.insnb.digitalization_service.processing.service.impl;

import com.insnb.digitalization_service.processing.entity.JobProcess;
import com.insnb.digitalization_service.processing.repository.JobProcessRepository;
import com.insnb.digitalization_service.processing.service.IJobProcessService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JobProcessServiceImpl implements IJobProcessService<JobProcess> {

    private final JobProcessRepository jobProcessRepository;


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
        return jobProcessRepository.findByStatusOrderByPriorityAscRequestDateAsc("PENDING",pageable);
    }

    @Override
    public Page<JobProcess> findByDocument(UUID documentId, Pageable pageable) {
        return jobProcessRepository.findByMedicalDocument_IdOrderByRequestDateDesc(documentId, pageable);
    }

    @Override
    @Transactional
    public JobProcess save(JobProcess jobProcess) {
        return jobProcessRepository.save(jobProcess);
    }


}

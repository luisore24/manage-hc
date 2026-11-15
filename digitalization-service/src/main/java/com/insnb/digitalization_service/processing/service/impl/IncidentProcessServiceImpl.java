package com.insnb.digitalization_service.processing.service.impl;

import com.insnb.digitalization_service.processing.entity.IncidentProcess;
import com.insnb.digitalization_service.processing.repository.IncidentProcessRepository;
import com.insnb.digitalization_service.processing.service.IIncidentProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IncidentProcessServiceImpl implements IIncidentProcessService<IncidentProcess> {

    private final IncidentProcessRepository incidentProcessRepository;

    @Override
    public List<IncidentProcess> findByJob(UUID jobId) {
        return incidentProcessRepository.findByJobProcess_IdOrderByOcurrenceDateDesc(jobId);
    }

    @Override
    public List<IncidentProcess> findUnsolved() {
        return incidentProcessRepository.findBySolvedFalseOrderByOcurrenceDateDesc();
    }

    @Override
    public List<IncidentProcess> findRetryableUnsolved() {
        return incidentProcessRepository.findByRetryableTrueAndSolvedFalse();
    }

    @Override
    public List<IncidentProcess> findByBatch(UUID batchId) {
        return incidentProcessRepository.findByBatchProcess_Id(batchId);
    }

    @Override
    public List<IncidentProcess> findByExecution(UUID executionId) {
        return incidentProcessRepository.findByExecutionProcess_Id(executionId);
    }

    @Override
    @Transactional
    public IncidentProcess registerIncident(IncidentProcess incident) {

        if (incident.getOcurrenceDate() == null) {
            incident.setOcurrenceDate(Instant.now());
        }

        if (incident.getSolved() == null) {
            incident.setSolved(false);
        }

        return incidentProcessRepository.save(incident);
    }

    @Override
    @Transactional
    public IncidentProcess save(IncidentProcess incident) {
        return incidentProcessRepository.save(incident);
    }

    @Override
    @Transactional
    public IncidentProcess resolveIncident(UUID incidentId, String resolutionDetail) {
        IncidentProcess incident = incidentProcessRepository.findById(incidentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la incidencia: " + incidentId
                ));

        if (Boolean.TRUE.equals(incident.getSolved())) {
            throw new IllegalStateException(
                    "La incidencia ya se encuentra resuelta."
            );
        }

        incident.setSolved(true);
        incident.setResolutionDate(Instant.now());
        incident.setDetailResolution(resolutionDetail);

        return incidentProcessRepository.save(incident);
    }
}

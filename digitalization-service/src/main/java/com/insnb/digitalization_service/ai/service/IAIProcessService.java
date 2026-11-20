package com.insnb.digitalization_service.ai.service;

import com.insnb.digitalization_service.ai.entity.AIProcess;

import java.util.Optional;
import java.util.UUID;

public interface IAIProcessService {

    AIProcess createProcess(UUID jobId, String modelName);

    Optional<AIProcess> findByJobId(UUID jobId);

    AIProcess startProcess(UUID processId);

    AIProcess completeProcess(UUID processId);

    AIProcess failProcess(UUID processId, String errorMessage);
}

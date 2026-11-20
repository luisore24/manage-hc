package com.insnb.digitalization_service.processing.event;

import java.util.UUID;

public record OCRJobCompletedEvent(UUID jobId) {
}

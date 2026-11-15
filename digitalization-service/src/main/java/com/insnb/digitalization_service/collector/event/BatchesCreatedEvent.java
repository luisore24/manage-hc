package com.insnb.digitalization_service.collector.event;

import java.util.List;
import java.util.UUID;

public record BatchesCreatedEvent(List<UUID> batchIds) {

    public BatchesCreatedEvent {
        batchIds = List.copyOf(batchIds);
    }
}
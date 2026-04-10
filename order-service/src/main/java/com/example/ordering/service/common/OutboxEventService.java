package com.example.ordering.service.common;

import com.example.ordering.model.entity.OutboxEvent;

import java.util.List;

public interface OutboxEventService {
    OutboxEvent create(OutboxEvent outboxEvent);

    List<OutboxEvent> findUnpublished(Integer limit, Integer maxLimitSize);

    long countDeadLettered(Integer maxRetries);
}

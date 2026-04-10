package com.example.ordering.service.common;

import com.example.ordering.model.entity.IdempotencyKey;

import java.util.UUID;

public interface IdempotencyService {

    IdempotencyKey create(String eventId, String aggregateId, String requestPayload);

    void markCompleted(UUID keyId, String responsePayload);

    void markFailed(UUID keyId, String errorMessage);

}

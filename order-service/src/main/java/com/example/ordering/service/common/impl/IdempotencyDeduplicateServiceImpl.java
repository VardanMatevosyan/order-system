package com.example.ordering.service.common.impl;

import com.example.ordering.exception.DuplicateEventException;
import com.example.ordering.model.entity.IdempotencyKey;
import com.example.ordering.repository.IdempotencyKeyRepository;
import com.example.ordering.service.common.IdempotencyService;
import com.example.ordering.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class IdempotencyDeduplicateServiceImpl implements IdempotencyService {

    IdempotencyKeyRepository idempotencyKeyRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public IdempotencyKey create(String eventId, String aggregateId, String requestPayload) {

        var optIdempotentKey = idempotencyKeyRepository.findByKey(eventId);

        if (optIdempotentKey.isPresent()) {
            var existingKey = optIdempotentKey.get();

            if (IdempotencyKey.IdempotencyStatus.FAILED.equals(existingKey.getStatus())) {
                log.info("Retrying previously failed event: key={}", eventId);
                existingKey.setStatus(IdempotencyKey.IdempotencyStatus.PROCESSING);
                existingKey.setErrorMessage(null);

                try {
                    IdempotencyKey saved = idempotencyKeyRepository.save(existingKey);
                    log.info("Save idempotency key for PROCESSING with key={}", saved.getKey());
                    return saved;
                } catch (ObjectOptimisticLockingFailureException e) {
                    log.warn("Race on FAILED→PROCESSING transition, another pod won: key={}",
                            eventId);
                    throw new DuplicateEventException("Race on FAILED retry, another pod won: key=" + eventId, e);
                }

            }
        }

        try {
            var idempotencyKey = IdempotencyKey.builder()
                    .key(eventId)
                    .aggregateId(UUID.fromString(aggregateId))
                    .requestPayload(requestPayload)
                    .status(IdempotencyKey.IdempotencyStatus.PROCESSING)
                    .build();
            var saved = idempotencyKeyRepository.save(idempotencyKey);
            log.info("Idempotency key claimed: key={}, aggregateId={}", eventId, aggregateId);
            return saved;
        } catch (ObjectOptimisticLockingFailureException e) {
            log.warn("Race condition on IdempotencyKey insert. Another pod won: key={}", eventId);
            throw new DuplicateEventException("Duplicate event on IdempotentKey insertion. Key={key}" + eventId, e);
        }

    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markCompleted(UUID keyId, String responsePayload) {
        var idempotencyKey = findByIdOrThrow(keyId);
        idempotencyKey.markCompleted(responsePayload);
        log.warn("Idempotency key marked completed: key={}", keyId);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(UUID keyId, String errorMessage) {
        var idempotencyKey = findByIdOrThrow(keyId);
        idempotencyKey.markFailed(errorMessage);
        log.warn("Idempotency key marked failed: keyId={}", keyId);
    }

    private IdempotencyKey findByIdOrThrow(UUID keyId) {
        return idempotencyKeyRepository
                .findById(keyId)
                .orElseThrow(() -> new NoSuchElementException("Can't found idempotencyKey by key=" + keyId));
    }

}

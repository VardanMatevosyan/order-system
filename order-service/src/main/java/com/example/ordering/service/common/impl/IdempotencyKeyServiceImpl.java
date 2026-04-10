package com.example.ordering.service.common.impl;

import com.example.ordering.exception.DuplicateEventException;
import com.example.ordering.model.entity.IdempotencyKey;
import com.example.ordering.repository.IdempotencyKeyRepository;
import com.example.ordering.service.common.IdempotencyKeyService;
import com.example.ordering.service.common.IdempotencyService;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class IdempotencyKeyServiceImpl implements IdempotencyKeyService {

    IdempotencyKeyRepository idempotencyKeyRepository;

    @Override
    @Transactional
    public void cleanupExpiredKeys(LocalDateTime now) {
        int deleted = idempotencyKeyRepository.deleteByExpiresAtBefore(now);
        log.info("Cleanup {} idempotency keys", deleted);
    }


}

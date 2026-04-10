package com.example.ordering.scheduler;

import com.example.ordering.service.common.IdempotencyKeyService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IdempotencyKeyCleanupScheduler {

    IdempotencyKeyService idempotencyKeyService;

    /**
     * Schedular deletes idempotency keys by current date every day by 2 AM.
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupExpiredKeys() {
        log.info("Start scheduler to cleanup idempotence keys at {}", LocalDateTime.now());
        idempotencyKeyService.cleanupExpiredKeys(LocalDateTime.now());
        log.info("End scheduler. Cleaned idempotency keys at {}", LocalDateTime.now());
    }

}

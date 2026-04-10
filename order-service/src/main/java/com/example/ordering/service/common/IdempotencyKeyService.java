package com.example.ordering.service.common;

import java.time.LocalDateTime;

public interface IdempotencyKeyService {

    void cleanupExpiredKeys(LocalDateTime now);

}

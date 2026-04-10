package com.example.ordering.model.event.common;

import com.example.ordering.model.entity.IdempotencyKey;

public record GuardIdempotencyKeyResult (
        GuardKeyState keyState,
        String responsePayload
) {
    public enum GuardKeyState {
        COMPLETED,
        FAILED,
        PROCESSING
    }

    static GuardIdempotencyKeyResult completed(IdempotencyKey key) {
        return new GuardIdempotencyKeyResult(GuardKeyState.COMPLETED, key.getResponsePayload());
    }

    static GuardIdempotencyKeyResult failed() {
        return new GuardIdempotencyKeyResult(GuardKeyState.FAILED, null);
    }

    static GuardIdempotencyKeyResult processing() {
        return new GuardIdempotencyKeyResult(GuardKeyState.PROCESSING, null);
    }
}

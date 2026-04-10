package com.example.ordering.model.entity;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@ToString()
@Table(name = "idempotency_keys", schema = "orders", indexes = {
        @Index(name = "idx_idempotency_key", columnList = "idempotency_key", unique = true),
        @Index(name = "idx_aggregate_id", columnList = "aggregate_id"),
        @Index(name = "idx_expires_at", columnList = "expires_at")
})
public class IdempotencyKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "UUID DEFAULT uuidv7()")
    UUID id;

    @Column(unique = true, nullable = false, length = 255)
    String key;

    @Column(name = "aggregate_id", nullable = false, updatable = false, columnDefinition = "UUID DEFAULT uuidv7()")
    UUID aggregateId;

    @Column(name = "request_payload", columnDefinition = "TEXT")
    String requestPayload;

    @Column(name = "response_payload", columnDefinition = "TEXT")
    String responsePayload;

    @Column(name = "error_message", columnDefinition = "TEXT")
    String errorMessage;

    @Column(nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    IdempotencyStatus status;

    @Column(name = "processed_at")
    LocalDateTime processedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    LocalDateTime createdAt;

    @Column(name = "expires_at")
    LocalDateTime expiresAt;

    @Version
    Long version;

    @PrePersist
    public void prePersist() {
        this.expiresAt = LocalDateTime.now().plusHours(168);
    }

    public void markCompleted(String response) {
        this.status = IdempotencyStatus.COMPLETED;
        this.responsePayload = response;
        this.processedAt = LocalDateTime.now();
    }

    public void markCompleted() {
        this.status = IdempotencyStatus.COMPLETED;
        this.processedAt = LocalDateTime.now();
    }

    public void markFailed(String errorMessage) {
        status = IdempotencyStatus.FAILED;
        this.processedAt = LocalDateTime.now();
        this.errorMessage = errorMessage;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        IdempotencyKey that = (IdempotencyKey) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public enum IdempotencyStatus {
        FAILED, PROCESSING, COMPLETED
    }
}

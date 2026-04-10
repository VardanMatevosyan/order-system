package com.example.ordering.model.entity;


import com.example.ordering.model.constant.OrderingEvent;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UuidGenerator;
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
@Table(name = "outbox_events", schema = "orders", indexes = {
        @Index(name = "idx_aggregate_id", columnList = "aggregate_id"),
        @Index(name = "idx_created_at", columnList = "created_at"),
        @Index(name = "idx_event_type", columnList = "event_type"),
        @Index(name = "idx_published_and_created_at", columnList = "published, created_at")
})
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "UUID DEFAULT uuidv7()")
    UUID id;

    @Column(name = "aggregate_id", nullable = false, updatable = false, columnDefinition = "UUID DEFAULT uuidv7()")
    UUID aggregateId;

    @Column(name = "aggregate_type", nullable = false)
    String aggregateType;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 100)
    OrderingEvent eventType;

    @Column(columnDefinition = "TEXT", nullable = false)
    String payload;

    @Column(name = "topic_name", nullable = false)
    String topicName;

    @Column(name = "error_reason", columnDefinition = "TEXT")
    String errorReason;

    @Column(name = "published", nullable = false)
    @Builder.Default
    Boolean published = false;

    @Column(name = "published_at")
    LocalDateTime publishedAt;

    @Column(name = "retry_count", nullable = false)
    @Builder.Default
    Integer retryCount = 0;

    @Column(name = "last_attempt_at")
    LocalDateTime lastAttemptAt;

    @Version
    Long version;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    LocalDateTime createdAt;

    public void markPublished() {
        setPublished(true);
        setPublishedAt(LocalDateTime.now());
        setLastAttemptAt(LocalDateTime.now());
    }

    public void recordFailure() {
        setRetryCount(this.retryCount + 1);
        setLastAttemptAt(LocalDateTime.now());
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        OutboxEvent outboxEvent = (OutboxEvent) o;
        return Objects.equals(id, outboxEvent.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

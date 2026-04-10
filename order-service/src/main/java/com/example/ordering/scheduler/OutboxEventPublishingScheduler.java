package com.example.ordering.scheduler;

import com.example.ordering.service.common.OutboxEventService;
import com.example.ordering.service.messaging.MessagePublisher;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OutboxEventPublishingScheduler {

    final OutboxEventService outboxEventService;
    final MessagePublisher<String> messagePublisher;

    @Value("${outbox.event.scheduler.max-retires:5}")
    Integer maxRetries;

    @Value("${outbox.event.scheduler.max-limit-size:5}")
    Integer maxLimitSize;


    @Scheduled(fixedDelayString = "${outbox.event.scheduler.delay-ms:15000}")
    @Transactional
    public void publishPendingEvents() {
        var pendingEvents = outboxEventService.findUnpublished(maxLimitSize, maxRetries);

        if (pendingEvents.isEmpty()) {
            return;
        }

        for (var outboxEvent : pendingEvents) {
            var topic = outboxEvent.getTopicName();
            var aggregateId = outboxEvent.getAggregateId();
            var payload = outboxEvent.getPayload();

            try {
                messagePublisher.publish(topic, aggregateId.toString(), payload);
                outboxEvent.markPublished();

                log.info(
                        "Outbox marked published: id={}, aggregateId={}, event={}",
                        outboxEvent.getId(), aggregateId, payload);
            } catch (Exception e) {
                outboxEvent.recordFailure();

                log.error(
                        "Outbox publish failed: id={}, aggregateId={}, retryCount={}, event={}, exception={}",
                        outboxEvent.getId(), aggregateId, outboxEvent.getRetryCount(), outboxEvent, e.getMessage());
            }
        }

        long deadLettered = outboxEventService.countDeadLettered(maxRetries);
        if (deadLettered > 0) {
            log.warn("Outbox dead-lettered events require manual inspection: count={}", deadLettered);
        }

    }


}

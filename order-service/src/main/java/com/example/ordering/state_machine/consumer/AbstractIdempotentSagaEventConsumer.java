package com.example.ordering.state_machine.consumer;

import com.example.ordering.exception.DuplicateEventException;
import com.example.ordering.model.entity.IdempotencyKey;
import com.example.ordering.model.event.SagaEvent;
import com.example.ordering.service.common.IdempotencyService;
import com.example.ordering.service.state_machine.event.EventStateMachineService;
import com.example.ordering.util.ObjectTransformMapper;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.MessageHeaders;

import static org.springframework.kafka.support.KafkaHeaders.*;

@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractIdempotentSagaEventConsumer<E extends SagaEvent> {

    EventStateMachineService<E> eventStateMachineService;
    IdempotencyService idempotencyService;
    protected ObjectTransformMapper objectTransformMapper;

    /**
     * Shared orchestration method — call this from every concrete @KafkaListener.
     * The early return on DuplicateEventException is preserved:
     * the try/catch for idempotency creation is separate from the
     * Returning from consumeEvent() returns from the @KafkaListener method
     * in the subclass, committing the offset cleanly.
     */
    protected void consumeEvent(E event) {

        var payload = objectTransformMapper.serialize(event);

        IdempotencyKey idempotencyKey;
        try {
            idempotencyKey = idempotencyService.create(event.getEventId(), event.getOrderId(), payload);
        } catch (DuplicateEventException e) {
            log.warn("Duplicate event: {}", e.getMessage());
            return;
        }

        try {
            eventStateMachineService.processEvent(event);
            idempotencyService.markCompleted(idempotencyKey.getId(), null);
        } catch (Exception e) {
            log.error(
                    "Failed to process event orderId={}. .Exception is {}",
                    event.getOrderId(), e.getMessage());
            idempotencyService.markFailed(idempotencyKey.getId(), e.getMessage());
            throw e;
        }

    }

    @DltHandler
    public void handleDlt(
            ConsumerRecord<String, String> consumerRecord,
            MessageHeaders headers, Acknowledgment ack) {
        log.error(
                """
                      Message has been retried 4 times but still failed.
                      This message will be discarded. Topic={}, orderId={}, consumed record={}.
                      ErrorMessage={}. Inspect the event in outbox_events table.
                      To publish event again update published column for this event to false.
                """,
                headers.get(RECEIVED_TOPIC), headers.get(KEY), consumerRecord.value(), headers.get(EXCEPTION_MESSAGE));
        handleDeadLetterEvent(consumerRecord, headers, ack);
    }

    protected abstract void handleDeadLetterEvent(ConsumerRecord<String, String> consumerRecord,
                                                  MessageHeaders headers,
                                                  Acknowledgment ack);
}

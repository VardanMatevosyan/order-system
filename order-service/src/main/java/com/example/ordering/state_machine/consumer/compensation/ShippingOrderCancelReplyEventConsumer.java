package com.example.ordering.state_machine.consumer.compensation;

import com.example.ordering.model.event.shipping.reply.ShippingOrderCancelReplyEvent;
import com.example.ordering.service.common.IdempotencyService;
import com.example.ordering.service.state_machine.event.EventStateMachineService;
import com.example.ordering.state_machine.consumer.AbstractIdempotentSagaEventConsumer;
import com.example.ordering.util.ObjectTransformMapper;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.MessageHeaders;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

import static org.springframework.kafka.support.KafkaHeaders.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingOrderCancelReplyEventConsumer
        extends AbstractIdempotentSagaEventConsumer<ShippingOrderCancelReplyEvent> {

    public ShippingOrderCancelReplyEventConsumer(
            @Qualifier("shippingOrderCancelReplyStateMachineServiceImpl")
            EventStateMachineService<ShippingOrderCancelReplyEvent> eventStateMachineService,
            IdempotencyService idempotencyService,
            ObjectTransformMapper objectTransformMapper) {
        super(eventStateMachineService, idempotencyService, objectTransformMapper);
    }

    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 2000, multiplier = 2, maxDelay = 20000),
            dltStrategy = DltStrategy.FAIL_ON_ERROR,
            autoCreateTopics = "true"
    )
    @KafkaListener(
            topics = "${kafka.topic.env-prefix}.shipping-order.order.cancel.reply.topic",
            groupId = "order-service-group")
    public void processShippingOrderCancelReplyEvent(
            ConsumerRecord<String, String> consumerRecord,
            MessageHeaders headers,
            Acknowledgment ack) {

        var eventValue = consumerRecord.value();
        var event = getDeserializeEvent(eventValue);

        log.info(
                "Start consuming products reserve replied message from topic {} for order id {}. Replied state is {}",
                headers.get(RECEIVED_TOPIC), headers.get(RECEIVED_KEY), event.getReplyEventResultState());

        consumeEvent(event);
        ack.acknowledge();

        log.info("Consumed message from topic {}", headers.get(RECEIVED_TOPIC));
    }

    @Override
    protected void handleDeadLetterEvent(ConsumerRecord<String, String> consumerRecord,
                                         MessageHeaders headers,
                                         Acknowledgment ack) {
        log.error(
                "In handleDeadLetterEvent for topic {} for orderId={}. In {} class.",
                headers.get(RECEIVED_TOPIC), headers.get(RECEIVED_KEY), this.getClass().getCanonicalName());
        ack.acknowledge();
    }

    private ShippingOrderCancelReplyEvent getDeserializeEvent(String eventValue) {
        return (ShippingOrderCancelReplyEvent) super.objectTransformMapper
                .deserialize(eventValue, ShippingOrderCancelReplyEvent.class);
    }
}

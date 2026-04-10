package com.example.ordering.state_machine.action.compensation;

import com.example.ordering.config.kafka.KafkaSagaTopic;
import com.example.ordering.model.constant.Currency;
import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.model.entity.OutboxEvent;
import com.example.ordering.model.event.payment.request.OrderPaymentRefundRequestEvent;
import com.example.ordering.service.common.OutboxEventService;
import com.example.ordering.util.ObjectTransformMapper;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class PaymentCompensationAction implements Action<OrderingState, OrderingEvent> {

    OutboxEventService outboxEventService;
    ObjectTransformMapper mapper;

    @Override
    public void execute(StateContext<OrderingState, OrderingEvent> context) {
        log.info("PaymentCompensationAction: for event {} ", context.getEvent());

        var topic = KafkaSagaTopic.getOrderPaymentRefundRequest();
        var sagaEvent = buildSagaEvent(context);

        log.info(
                "Start creating outbox payment compensation event for orderId={} to topic={}, userId={}",
                sagaEvent.getOrderId(), topic, sagaEvent.getUserId());

        var outboxEvent = buildOutboxEvent(sagaEvent, context.getEvent(), topic);
        outboxEventService.create(outboxEvent);

        log.info("Created event to topic {} for payment compensation", topic);
    }

    private OutboxEvent buildOutboxEvent(OrderPaymentRefundRequestEvent sagaEvent,
                                         OrderingEvent eventType,
                                         String topicName) {
        String payload = mapper.serialize(sagaEvent);
        return OutboxEvent.builder()
                .topicName(topicName)
                .aggregateId(UUID.fromString(sagaEvent.getOrderId()))
                .aggregateType("Payment")
                .eventType(eventType)
                .payload(payload)
                .published(false)
                .lastAttemptAt(LocalDateTime.now())
                .build();
    }

    @SuppressWarnings("unchecked")
    private OrderPaymentRefundRequestEvent buildSagaEvent(StateContext<OrderingState, OrderingEvent> sc) {
        var variables = sc.getExtendedState().getVariables();
        var userId = (String) variables.get("userId");
        var orderId = (String) variables.get("orderId");
        var totalAmount = (BigDecimal) variables.get("totalAmount");
        var currency = (Currency) variables.get("currency");
        return new OrderPaymentRefundRequestEvent(orderId, userId, totalAmount, currency);
    }
}

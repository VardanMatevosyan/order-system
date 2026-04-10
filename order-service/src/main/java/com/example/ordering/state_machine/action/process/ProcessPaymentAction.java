package com.example.ordering.state_machine.action.process;

import com.example.ordering.config.kafka.KafkaSagaTopic;
import com.example.ordering.model.constant.Currency;
import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.model.entity.OutboxEvent;
import com.example.ordering.model.event.payment.request.OrderPaymentProcessRequestEvent;
import com.example.ordering.service.common.OutboxEventService;
import com.example.ordering.util.ObjectTransformMapper;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class ProcessPaymentAction implements Action<OrderingState, OrderingEvent> {

    OutboxEventService outboxEventService;
    ObjectTransformMapper mapper;

    @Override
    @Transactional
    public void execute(StateContext<OrderingState, OrderingEvent> context) {
        var event = buildSagaEvent(context);
        var topic = KafkaSagaTopic.getOrderPaymentProcessRequest();

        log.info("Start saga payment processing in from orchestrator for order id {}", event.getOrderId());

        var outboxEvent = buildOutboxEvent(event, context.getEvent(), topic);
        outboxEventService.create(outboxEvent);

        log.info(
                "Send payment processing event to topic {} for order id {} and user id {}",
                topic, event.getOrderId(), event.getUserId());
    }

    private OutboxEvent buildOutboxEvent(OrderPaymentProcessRequestEvent event,
                                         OrderingEvent eventType,
                                         String topicName) {
        String payload = mapper.serialize(event);
        return OutboxEvent.builder()
                .topicName(topicName)
                .aggregateId(UUID.fromString(event.getOrderId()))
                .aggregateType("Payment")
                .eventType(eventType)
                .payload(payload)
                .published(false)
                .lastAttemptAt(LocalDateTime.now())
                .build();
    }


    @SuppressWarnings("unchecked")
    private OrderPaymentProcessRequestEvent buildSagaEvent(StateContext<OrderingState, OrderingEvent> sc) {
        var variables = sc.getExtendedState().getVariables();
        var userId = (String) variables.get("userId");
        var orderId = (String) variables.get("orderId");
        var totalAmount = (BigDecimal) variables.get("totalAmount");
        var currency = (Currency) variables.get("currency");
        return new OrderPaymentProcessRequestEvent(orderId, userId, totalAmount, currency);
    }


}

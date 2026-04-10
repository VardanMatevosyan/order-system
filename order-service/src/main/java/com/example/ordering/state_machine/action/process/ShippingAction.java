package com.example.ordering.state_machine.action.process;

import com.example.ordering.config.kafka.KafkaSagaTopic;
import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.model.dto.ProductDto;
import com.example.ordering.model.entity.OutboxEvent;
import com.example.ordering.model.event.shipping.request.OrderShippingScheduleRequestEvent;
import com.example.ordering.service.common.OutboxEventService;
import com.example.ordering.util.ObjectTransformMapper;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;
import org.springframework.stereotype.Component;
//import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class ShippingAction implements Action<OrderingState, OrderingEvent> {

    OutboxEventService outboxEventService;
    ObjectTransformMapper mapper;

    @Override
    public void execute(StateContext<OrderingState, OrderingEvent> context) {
        log.info("Products shipping processing");

        var event = buildSagaEvent(context);
        var topic = KafkaSagaTopic.getOrderShippingScheduleRequest();

        log.info(
                "Start publishing shipping event process for products {} for order id {}. User id is {}",
                event.getProducts(), event.getOrderId(), event.getUserId());

        var outboxEvent = buildOutboxEvent(event, context.getEvent(), topic);
        outboxEventService.create(outboxEvent);

        log.info("Send event to topic {} for products reservation", topic);

    }

    private OutboxEvent buildOutboxEvent(OrderShippingScheduleRequestEvent event,
                                         OrderingEvent eventType,
                                         String topicName) {
        String payload = mapper.serialize(event);
        return OutboxEvent.builder()
                .topicName(topicName)
                .aggregateId(UUID.fromString(event.getOrderId()))
                .aggregateType("Shipping")
                .eventType(eventType)
                .payload(payload)
                .published(false)
                .lastAttemptAt(LocalDateTime.now())
                .build();
    }

    @SuppressWarnings("unchecked")
    private OrderShippingScheduleRequestEvent buildSagaEvent(StateContext<OrderingState, OrderingEvent> sc) {
        var variables = sc.getExtendedState().getVariables();
        var products = (List<ProductDto>) variables.get("products");
        var userId = (String) variables.get("userId");
        var orderId = (String) variables.get("orderId");
        return new OrderShippingScheduleRequestEvent(orderId, userId, products);
    }


}

package com.example.ordering.state_machine.action.compensation;

import com.example.ordering.config.kafka.KafkaSagaTopic;
import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.model.dto.ProductDto;
import com.example.ordering.model.entity.OutboxEvent;
import com.example.ordering.model.event.inventory.request.OrderInventoryProductReleaseRequestEvent;
import com.example.ordering.service.common.OutboxEventService;
import com.example.ordering.service.messaging.MessagePublisher;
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
public class InventoryCompensationAction implements Action<OrderingState, OrderingEvent> {

    OutboxEventService outboxEventService;
    ObjectTransformMapper mapper;


    @Override
    public void execute(StateContext<OrderingState, OrderingEvent> context) {
        var topic = KafkaSagaTopic.getOrderInventoryProductReleaseRequest();
        var sagaEvent = buildSagaEvent(context);

        log.info(
                "Start creating inventory compensation event for products {}, order id {} to topic {}. User id is {}",
                sagaEvent.getProducts(), sagaEvent.getOrderId(), topic, sagaEvent.getUserId());

        var outboxEvent = buildOutboxEvent(sagaEvent, context.getEvent(), topic);
        outboxEventService.create(outboxEvent);

        log.info("created event to topic {} for products reservation", topic);
    }

    private OutboxEvent buildOutboxEvent(OrderInventoryProductReleaseRequestEvent sagaEvent,
                                         OrderingEvent eventType,
                                         String topicName) {
        String payload = mapper.serialize(sagaEvent);
        return OutboxEvent.builder()
                .topicName(topicName)
                .aggregateId(UUID.fromString(sagaEvent.getOrderId()))
                .aggregateType("Inventory")
                .eventType(eventType)
                .payload(payload)
                .published(false)
                .lastAttemptAt(LocalDateTime.now())
                .build();
    }

    @SuppressWarnings("unchecked")
    private OrderInventoryProductReleaseRequestEvent buildSagaEvent(StateContext<OrderingState, OrderingEvent> sc) {
        var variables = sc.getExtendedState().getVariables();
        var products = (List<ProductDto>) variables.get("products");
        var userId = (String) variables.get("userId");
        var orderId = (String) variables.get("orderId");
        return new OrderInventoryProductReleaseRequestEvent(orderId, userId, products);
    }
}

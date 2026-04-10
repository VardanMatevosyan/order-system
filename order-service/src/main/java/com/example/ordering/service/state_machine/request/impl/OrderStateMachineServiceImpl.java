package com.example.ordering.service.state_machine.request.impl;

import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.model.dto.OrderPurchaseRequestDto;
import com.example.ordering.service.state_machine.AbstractStateMachineService;
import com.example.ordering.service.state_machine.request.OrderStateMachineService;
import com.example.ordering.util.UuidGenerator;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachinePersist;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.persist.StateMachinePersister;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class OrderStateMachineServiceImpl
        extends AbstractStateMachineService<OrderingState, OrderingEvent, String>
        implements OrderStateMachineService {

    public OrderStateMachineServiceImpl(StateMachineFactory<OrderingState, OrderingEvent> stateMachineFactory,
                                        StateMachinePersister<OrderingState, OrderingEvent, String> persister,
                                        StateMachinePersist<OrderingState, OrderingEvent, String> stateMachinePersist) {
        super(stateMachineFactory, persister, stateMachinePersist);
    }

    @Override
    public void processOrder(OrderPurchaseRequestDto request, String idempotencyKey) {
        var orderId = UuidGenerator.generate7();
        var message = buildReserveInventoryMessage(request, idempotencyKey);
        var variables = buildVariables(request, orderId);

        log.info("Start processing order request with id {}", orderId);

        handleEvent(orderId, message, variables);
    }

    private Map<String, Object> buildVariables(OrderPurchaseRequestDto request, String orderId) {
        return Map.of(
                "products", request.getProducts(),
                "shippingAddress", request.getShippingAddressDto(),
                "userId", request.getUserId(),
                "orderId", orderId,
                "totalAmount", request.getTotalAmount(),
                "currency", request.getCurrency(),
                OrderPurchaseRequestDto.class.getCanonicalName(), request);
    }

    private Message<OrderingEvent> buildReserveInventoryMessage(OrderPurchaseRequestDto request,
                                                                String idempotencyKey) {
        return MessageBuilder.createMessage(
                OrderingEvent.INVENTORY_RESERVE,
                new MessageHeaders(Map.of(
                        MessageHeaders.TIMESTAMP, LocalDateTime.now(),
                        "idempotencyKey", idempotencyKey,
                        OrderPurchaseRequestDto.class.getCanonicalName(), request)));
    }


}

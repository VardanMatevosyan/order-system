package com.example.ordering.state_machine.listener;

import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.annotation.OnStateChanged;
import org.springframework.statemachine.annotation.WithStateMachine;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@WithStateMachine
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class OrderingStateMachineListener {

    @OnStateChanged(source = "PENDING", target = "ORDER_CANCELLED")
    public void fromPendingToOrderCanceled(Message<OrderingState> message,
                                           StateContext<OrderingState, OrderingEvent> context) {
        log.info("state changed from PENDING to ORDER_CANCELLED. Message : {}", message);
    }

    @OnStateChanged(source = "INVENTORY_PROCESSING", target = "ORDER_CANCELLED")
    public void fromInventoryProcessingToOrderCanceled(Message<OrderingState> message,
                                                       StateContext<OrderingState, OrderingEvent> context) {
        log.info("state changed from INVENTORY_PROCESSING to ORDER_CANCELLED. Message : {}", message);
    }

    @OnStateChanged(source = "INVENTORY_COMPENSATING", target = "ORDER_CANCELLED")
    public void fromInventoryCompensatingToOrderCanceled(Message<OrderingState> message,
                                                       StateContext<OrderingState, OrderingEvent> context) {
        log.info("state changed from INVENTORY_COMPENSATING to ORDER_CANCELLED. Message : {}", message);
    }

    @OnStateChanged(source = "PAYMENT_COMPLETED", target = "ORDER_COMPLETED")
    public void fromPaymentCompletedToOrderCompleted(Message<OrderingState> message,
                                                     StateContext<OrderingState, OrderingEvent> context) {
        log.info("state changed from v to ORDER_COMPLETED. Message : {}", message);
    }

}

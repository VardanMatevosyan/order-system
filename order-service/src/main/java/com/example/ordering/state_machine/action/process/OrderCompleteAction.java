package com.example.ordering.state_machine.action.process;

import com.example.ordering.exception.StateMachineException;
import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.service.common.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;
import org.springframework.stereotype.Component;

import static com.example.ordering.model.constant.OrderingState.ORDER_COMPLETED;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class OrderCompleteAction implements Action<OrderingState, OrderingEvent> {

    OrderService orderService;

    @Override
    public void execute(StateContext<OrderingState, OrderingEvent> context) {
        var orderId = context.getExtendedState().get("orderId", String.class);
        if (orderId == null) {
            log.error("Order ID is missing in the extended state context");
            throw new StateMachineException("Order ID is missing in the extended state context");
        }
        orderService.updateState(orderId, ORDER_COMPLETED);
        log.info("Order completed: orderId={}", orderId);
    }

}

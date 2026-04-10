package com.example.ordering.state_machine.action.compensation;

import com.example.ordering.exception.DataAccessEntityException;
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

import static com.example.ordering.model.constant.OrderingState.ORDER_CANCELLED;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class OrderCancelledCompensationAction implements Action<OrderingState, OrderingEvent> {

    OrderService orderService;

    @Override
    public void execute(StateContext<OrderingState, OrderingEvent> context) {
        var variables = context.getExtendedState().getVariables();
        var orderId = (String) variables.get("orderId");

        if (orderId == null) {
            log.error("Order ID is missing in the extended state context");
            throw new StateMachineException("Order ID is missing in the extended state context");
        }

        log.info("OrderCancelledCompensationAction executing: event={}, orderId={}", context.getEvent(), orderId);

        try {
            orderService.updateState(orderId, ORDER_CANCELLED);
            log.info("Order compensated: orderId={}, state={}", orderId, ORDER_CANCELLED);
        } catch (DataAccessEntityException e) {
            log.error(
                    "Failed to update order state for orderId={}, state={}: {}",
                    orderId, ORDER_CANCELLED, e.getMessage(), e);
            throw e;
        }


    }
}

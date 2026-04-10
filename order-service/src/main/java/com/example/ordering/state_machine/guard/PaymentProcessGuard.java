package com.example.ordering.state_machine.guard;

import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.guard.Guard;
import org.springframework.stereotype.Component;


@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class PaymentProcessGuard implements Guard<OrderingState, OrderingEvent> {

    @Override
    public boolean evaluate(StateContext<OrderingState, OrderingEvent> context) {
        log.info("Payment process guard");
        return true;
    }
}

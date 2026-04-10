package com.example.ordering.state_machine.action.error;

import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class ErrorAction implements Action<OrderingState, OrderingEvent> {

    @Override
    public void execute(StateContext<OrderingState, OrderingEvent> context) {
        // generic error action for now
        log.error("Error during state machine state transition {}", context.getException().getMessage());
    }
}

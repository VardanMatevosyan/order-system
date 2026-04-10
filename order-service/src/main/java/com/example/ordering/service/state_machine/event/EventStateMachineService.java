package com.example.ordering.service.state_machine.event;

import com.example.ordering.model.event.SagaEvent;

public interface EventStateMachineService<E extends SagaEvent> {
    void processEvent(E event);
}

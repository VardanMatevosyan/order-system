package com.example.ordering.service.state_machine;

import org.springframework.messaging.Message;

import java.util.Map;

public interface StateMachineService<I, E> {
    void handleEvent(I stateMachineId, Message<E> message, Map<String, Object> variables);
}

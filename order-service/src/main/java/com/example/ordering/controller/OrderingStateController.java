package com.example.ordering.controller;

import com.example.ordering.model.constant.OrderingEvent;
import com.example.ordering.model.constant.OrderingState;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.statemachine.StateMachineContext;
import org.springframework.statemachine.StateMachinePersist;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("api/v1/orders")
public class OrderingStateController {

    StateMachinePersist<OrderingState, OrderingEvent, String> smPersist;

    @GetMapping("/state/{orderId}")
    public ResponseEntity<String> getOrderingState(@PathVariable String orderId) throws Exception {
        StateMachineContext<OrderingState, OrderingEvent> smContext = smPersist.read(orderId);
        return ResponseEntity.ok(smContext.getState().name());
    }


}

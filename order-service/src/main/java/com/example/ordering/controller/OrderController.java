package com.example.ordering.controller;

import com.example.ordering.model.dto.OrderPurchaseRequestDto;
import com.example.ordering.service.state_machine.request.OrderStateMachineService;
import com.example.ordering.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("api/v1/purchase")
public class OrderController {

    OrderStateMachineService orderStateMachineService;

    @PostMapping
    public ResponseEntity<String> buyOrder(
            @RequestHeader(value = "IDEMPOTENCY-KEY") String idempotencyKey,
            @RequestBody final OrderPurchaseRequestDto orderPurchaseRequestDto) {
        orderStateMachineService.processOrder(orderPurchaseRequestDto, idempotencyKey);
        return ResponseEntity.ok("Order is processing");
    }


}

package com.example.ordering.service.state_machine.request;

import com.example.ordering.model.dto.OrderPurchaseRequestDto;

public interface OrderStateMachineService {

    void processOrder(OrderPurchaseRequestDto orderPurchaseRequestDto, String idempotencyKey);

}

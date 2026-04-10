package com.example.ordering.service.common;

import com.example.ordering.model.constant.OrderingState;
import com.example.ordering.model.entity.order.Order;

import java.math.BigDecimal;

public interface OrderService {
    Order create(Order order);

    void updateState(String orderId, OrderingState orderingState);

    void updateTotalPrice(String orderId, BigDecimal totalPrice);
}
